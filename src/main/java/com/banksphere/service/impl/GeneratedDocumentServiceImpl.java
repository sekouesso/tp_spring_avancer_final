package com.banksphere.service.impl;

import com.banksphere.aspect.annotation.Audit;
import com.banksphere.config.AppProperties;
import com.banksphere.dto.response.GeneratedDocumentDto;
import com.banksphere.entity.BankAccount;
import com.banksphere.entity.BankTransaction;
import com.banksphere.entity.GeneratedDocument;
import com.banksphere.enums.DocumentType;
import com.banksphere.exception.BusinessException;
import com.banksphere.filter.specification.SoftDeleteSpecification;
import com.banksphere.mapper.GeneratedDocumentMapper;
import com.banksphere.repository.BankAccountRepository;
import com.banksphere.repository.BankTransactionRepository;
import com.banksphere.repository.GeneratedDocumentRepository;
import com.banksphere.service.GeneratedDocumentService;
import com.banksphere.service.PdfGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class GeneratedDocumentServiceImpl implements GeneratedDocumentService {

    private final GeneratedDocumentRepository documentRepository;
    private final BankAccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;
    private final PdfGeneratorService pdfGeneratorService;
    private final GeneratedDocumentMapper documentMapper;
    private final AppProperties appProperties;

    @Audit(action = "GENERATE_STATEMENT", module = "DOCUMENT", description = "Génération d'un relevé de compte")
    @Override
    public GeneratedDocumentDto generateAccountStatement(String accountNumber) {
        if (!appProperties.getDocument().isDocumentGenerationEnabled()) {
            throw new BusinessException("La génération de documents est actuellement désactivée.");
        }
        BankAccount account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new BusinessException("Compte introuvable"));

        GeneratedDocument doc = new GeneratedDocument();
        doc.setDocumentNumber("REL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        doc.setDocumentType(DocumentType.STATEMENT);
        doc.setFileName("releve-" + accountNumber + "-" + System.currentTimeMillis() + ".pdf");
        doc.setMimeType("application/pdf");
        doc.setGeneratedAt(LocalDateTime.now());
        doc.setGeneratedBy(account.getCustomer().getUser());
        doc.setOwner(account.getCustomer().getUser());
        doc.setAccount(account);

        // Génération + sauvegarde du PDF sur disque
        String storagePath = pdfGeneratorService.generateAndSavePdf(doc);
        doc.setStoragePath(storagePath);

        doc = documentRepository.save(doc);

        return documentMapper.toDto(doc);
    }

    @Audit(action = "GENERATE_RECEIPT", module = "DOCUMENT", description = "Génération d'un reçu de virement")
    @Override
    public GeneratedDocumentDto generateTransferReceipt(Long transactionId) {
        BankTransaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new BusinessException("Transaction introuvable"));

        GeneratedDocument doc = new GeneratedDocument();
        doc.setDocumentNumber("REC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        doc.setDocumentType(DocumentType.TRANSFER_RECEIPT);
        doc.setFileName("recu-" + transaction.getReference() + ".pdf");
        doc.setMimeType("application/pdf");
        doc.setGeneratedAt(LocalDateTime.now());
        doc.setGeneratedBy(transaction.getInitiatedBy());
        doc.setOwner(transaction.getInitiatedBy());
        doc.setAccount(transaction.getSourceAccount());
        doc.setTransaction(transaction);

        // Génération + sauvegarde du PDF sur disque
        String storagePath = pdfGeneratorService.generateAndSavePdf(doc);
        doc.setStoragePath(storagePath);

        doc = documentRepository.save(doc);

        return documentMapper.toDto(doc);
    }



    @Audit(action = "GET_MY_DOCUMENTS", module = "DOCUMENT")
    @Override
    public Page<GeneratedDocumentDto> getMyDocuments(Pageable pageable) {
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        // Utilisation de Specification pour plus de sécurité et de cohérence
        Specification<GeneratedDocument> spec = SoftDeleteSpecification.notDeleted();
        if (currentEmail==null) {
            throw new BusinessException("Accès refusé à ce document");
        }

            spec.and((root, query, cb) -> cb.equal(root.get("owner").get("email"), currentEmail));
        return documentRepository.findAll(spec, pageable)
                .map(documentMapper::toDto);
    }

    @Audit(action = "GET_DOCUMENT_BY_ID", module = "DOCUMENT")
    @Override
    public GeneratedDocumentDto getDocumentById(Long id) {
        GeneratedDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Document introuvable"));

        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!doc.getOwner().getEmail().equals(currentEmail)) {
            throw new BusinessException("Accès refusé à ce document");
        }

        return documentMapper.toDto(doc);
    }
}