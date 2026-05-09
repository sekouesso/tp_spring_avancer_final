package com.banksphere.service.impl;

import com.banksphere.aspect.annotation.Audit;
import com.banksphere.config.AppProperties;
import com.banksphere.dto.request.CreateBeneficiaryRequest;
import com.banksphere.dto.response.BeneficiaryDto;
import com.banksphere.exception.BusinessException;
import com.banksphere.filter.specification.SoftDeleteSpecification;
import com.banksphere.mapper.BeneficiaryMapper;
import com.banksphere.entity.Beneficiary;
import com.banksphere.repository.BeneficiaryRepository;
import com.banksphere.service.BeneficiaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class BeneficiaryServiceImpl implements BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final BeneficiaryMapper beneficiaryMapper;
    private final AppProperties appProperties;

    @Audit(action = "CREATE_BENEFICIARY", module = "BENEFICIARY", description = "Ajout d'un bénéficiaire")
    @Transactional
    @Override
    public BeneficiaryDto addBeneficiary(CreateBeneficiaryRequest request) {
        if (!appProperties.getBusiness().isBeneficiaryCreationEnabled()) {
            throw new BusinessException("La création de bénéficiaires est actuellement désactivée par l'administration.");
        }
        //String currentEmail = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
        Beneficiary beneficiary = beneficiaryMapper.toEntity(request);
        beneficiary = beneficiaryRepository.save(beneficiary);
        return beneficiaryMapper.toDto(beneficiary);
    }

    @Audit(action = "GET_MY_BENEFICIARIES", module = "BENEFICIARY")
    @Override
    public Page<BeneficiaryDto> getMyBeneficiaries(Pageable pageable) {
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        Specification<Beneficiary> spec = SoftDeleteSpecification.notDeleted();
           spec = spec.and((root, query, cb) ->
                        cb.equal(root.get("owner").get("user").get("email"), currentEmail));

        return beneficiaryRepository.findAll(spec, pageable)
                .map(beneficiaryMapper::toDto);
    }

    @Audit(action = "DELETE_BENEFICIARY", module = "BENEFICIARY", description = "Suppression logique d'un bénéficiaire")
    @Transactional
    @Override
    public void deleteBeneficiary(Long id) {
        Beneficiary beneficiary = beneficiaryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Bénéficiaire introuvable"));

        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!beneficiary.getOwner().getUser().getEmail().equals(currentEmail)) {
            throw new BusinessException("Ce bénéficiaire ne vous appartient pas");
        }

        beneficiary.softDelete();
        beneficiaryRepository.save(beneficiary);
    }
}
