package com.banksphere.mapper;

import com.banksphere.dto.request.CreateBeneficiaryRequest;
import com.banksphere.dto.response.BeneficiaryDto;
import com.banksphere.entity.Beneficiary;
import com.banksphere.enums.BeneficiaryStatus;
import com.banksphere.enums.BeneficiaryType;
import org.springframework.stereotype.Component;

@Component
public class BeneficiaryMapper {

    // Request → Entity
    public Beneficiary toEntity(CreateBeneficiaryRequest request) {
        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setLabel(request.getLabel());
        beneficiary.setBeneficiaryType(BeneficiaryType.valueOf(request.getBeneficiaryType()));
        beneficiary.setAccountNumber(request.getAccountNumber());
        beneficiary.setIban(request.getIban());
        beneficiary.setBankName(request.getBankName());
        beneficiary.setBankCode(request.getBankCode());
        beneficiary.setPhoneNumber(request.getPhoneNumber());
        beneficiary.setEmail(request.getEmail());
        beneficiary.setStatus(BeneficiaryStatus.PENDING);
        return beneficiary;
    }

    // Entity → Response Record
    public BeneficiaryDto toDto(Beneficiary beneficiary) {
        return new BeneficiaryDto(
                beneficiary.getId(),
                beneficiary.getLabel(),
                beneficiary.getBeneficiaryType().name(),
                beneficiary.getAccountNumber(),
                beneficiary.getIban(),
                beneficiary.getStatus().name(),
                beneficiary.getValidatedAt()
        );
    }
}