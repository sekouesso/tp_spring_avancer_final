package com.banksphere.service.impl;

import com.banksphere.aspect.annotation.Audit;
import com.banksphere.config.AppProperties;
import com.banksphere.constant.MessageConstant;
import com.banksphere.dto.request.OtpValidationRequest;
import com.banksphere.dto.request.TransactionSearchDto;
import com.banksphere.dto.request.TransferRequest;
import com.banksphere.dto.response.BankTransactionDto;
import com.banksphere.entity.Beneficiary;
import com.banksphere.enums.*;
import com.banksphere.exception.BusinessException;
import com.banksphere.filter.specification.SoftDeleteSpecification;
import com.banksphere.filter.specification.TransactionSpecification;
import com.banksphere.mapper.TransactionMapper;
import com.banksphere.entity.BankAccount;
import com.banksphere.entity.BankTransaction;
import com.banksphere.repository.BankAccountRepository;
import com.banksphere.repository.BankTransactionRepository;
import com.banksphere.repository.BeneficiaryRepository;
import com.banksphere.service.NotificationService;
import com.banksphere.service.OtpChallengeService;
import com.banksphere.service.TransactionService;
import com.banksphere.util.MessageUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final BankTransactionRepository transactionRepository;
    private final BankAccountRepository accountRepository;
    private final TransactionMapper transactionMapper;
    private final BeneficiaryRepository beneficiaryRepository;
    private final OtpChallengeService  otpChallengeService;
    private final MessageUtils messageUtils;
    private final NotificationService notificationService;
    private final AppProperties appProperties;

    private static final BigDecimal OTP_THRESHOLD = new BigDecimal("500000"); // 500 000 XOF

    @Audit(action = "CREATE_TRANSFER", module = "TRANSACTION", description = "Création d'un virement")
    @Transactional
    @Override
    public BankTransactionDto createTransfer(TransferRequest request) {

        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        // ====================== 1. Récupération du compte source ======================
        System.out.println(request.getSourceAccountNumber());
        BankAccount sourceAccount = accountRepository.findByAccountNumber(request.getSourceAccountNumber())
                .orElseThrow(() -> new BusinessException("Compte source introuvable"));

        if (!sourceAccount.getCustomer().getUser().getEmail().equals(currentEmail)) {
            throw new BusinessException("Vous n'êtes pas autorisé à débiter ce compte");
        }

        if (sourceAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BusinessException(messageUtils.getMessage(MessageConstant.ERROR_INSUFFICIENT_BALANCE));
        }

        if (sourceAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException("Le compte source n'est pas actif");
        }


        // ====================== RÈGLE MÉTIER OTP (section 4.3 + OtpChallenge) ======================
        if (request.getAmount().compareTo(BigDecimal.valueOf(appProperties.getBusiness().getTransferOtpThreshold())) >= 0) {
            // Exiger un OTP
            if (request.getOtpCode() == null || request.getOtpCode().isBlank()) {
                throw new BusinessException("Code OTP obligatoire pour les virements supérieurs à "
                        + appProperties.getBusiness().getTransferOtpThreshold() + " XOF");
            }

            boolean otpValid = otpChallengeService.validateOtp(
                    new OtpValidationRequest(
                            sourceAccount.getCustomer().getUser().getId(),
                            OtpPurpose.TRANSFER_CONFIRMATION,
                            request.getOtpCode(),
                            null   // optionnel
                    )
            );


            if (!otpValid) {
                throw new BusinessException(messageUtils.getMessage(MessageConstant.ERROR_INVALID_OTP));
            }

        }

        // ====================== 2. Création de la transaction ======================
        BankTransaction transaction = new BankTransaction();
        transaction.setReference("TRF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        transaction.setType(request.isExternal() ? TransactionType.TRANSFER_EXTERNAL : TransactionType.TRANSFER_INTERNAL);
        transaction.setChannel(TransactionChannel.WEB);
        transaction.setAmount(request.getAmount());
        transaction.setFeeAmount(BigDecimal.ZERO);
        transaction.setNetAmount(request.getAmount());
        transaction.setCurrency("XOF");
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setReason(request.getReason());
        transaction.setExecutedAt(LocalDateTime.now());
        transaction.setSourceAccount(sourceAccount);
        transaction.setInitiatedBy(sourceAccount.getCustomer().getUser());

        // ====================== 3. Débit du compte source ======================
        sourceAccount.setBalance(sourceAccount.getBalance().subtract(request.getAmount()));
        sourceAccount.setAvailableBalance(sourceAccount.getAvailableBalance().subtract(request.getAmount()));

        // ====================== 4. Crédit / Association bénéficiaire ======================
        if (!request.isExternal()) {
            // === Virement INTERNE ===
            BankAccount targetAccount = accountRepository.findByAccountNumber(request.getTargetAccountNumberOrBeneficiaryId())
                    .orElseThrow(() -> new BusinessException("Compte cible introuvable"));

            targetAccount.setBalance(targetAccount.getBalance().add(request.getAmount()));
            targetAccount.setAvailableBalance(targetAccount.getAvailableBalance().add(request.getAmount()));

            transaction.setTargetAccount(targetAccount);
            accountRepository.save(targetAccount);

        } else {
            // === Virement EXTERNE ===
            try {
                Long beneficiaryId = Long.parseLong(request.getTargetAccountNumberOrBeneficiaryId());

                Beneficiary beneficiary = beneficiaryRepository.findById(beneficiaryId)
                        .orElseThrow(() -> new BusinessException("Bénéficiaire introuvable"));

                // Vérification de propriété du bénéficiaire
                if (!beneficiary.getOwner().getUser().getEmail().equals(currentEmail)) {
                    throw new BusinessException("Ce bénéficiaire ne vous appartient pas");
                }

                transaction.setBeneficiary(beneficiary);

            } catch (NumberFormatException e) {
                throw new BusinessException("ID de bénéficiaire invalide pour un virement externe");
            }
        }

        // ====================== 5. Sauvegarde finale ======================
        accountRepository.save(sourceAccount);
        transaction = transactionRepository.save(transaction);

        if (request.getAmount().compareTo(OTP_THRESHOLD) >= 0 && request.getOtpCode() != null) {
            // On peut mettre à jour l'OTP pour garder la traçabilité
            // (cette méthode est à ajouter dans OtpChallengeService)
            otpChallengeService.linkOtpToTransaction(
                    sourceAccount.getCustomer().getUser().getId(),
                    OtpPurpose.TRANSFER_CONFIRMATION,
                    transaction.getId()
            );
        }


        // ====================== NOTIFICATION APRÈS VIREMENT RÉUSSI ======================
        notificationService.sendTransferConfirmation(
                sourceAccount.getCustomer().getUser().getId(),
                transaction.getReference(),
                request.getAmount().toString(),
                request.isExternal() ? "Bénéficiaire externe" : request.getTargetAccountNumberOrBeneficiaryId()
        );


        return transactionMapper.toDto(transaction);
    }


    @Audit(action = "SEARCH_TRANSACTIONS", module = "TRANSACTION", description = "Recherche paginée des transactions")
    @Override
    public Page<BankTransactionDto> searchTransactions(TransactionSearchDto searchDto, Pageable pageable) {
        Specification<BankTransaction> spec = SoftDeleteSpecification.notDeleted();

        if (searchDto != null) {
            spec = spec.and(TransactionSpecification.withSearch(searchDto));
        }
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        // Pour un client, on filtre automatiquement sur ses comptes
        if (!SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT") || a.getAuthority().equals("ROLE_ADMIN"))) {

            spec = spec.and((root, query, cb) ->
                    cb.or(
                            cb.equal(root.get("sourceAccount").get("customer").get("user").get("email"), currentEmail),
                            cb.equal(root.get("targetAccount").get("customer").get("user").get("email"), currentEmail)
                    ));
        }

        return transactionRepository.findAll(spec, pageable)
                .map(transactionMapper::toDto);
    }
}