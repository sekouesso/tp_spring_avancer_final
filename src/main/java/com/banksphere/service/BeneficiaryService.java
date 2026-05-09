package com.banksphere.service;

import com.banksphere.dto.request.CreateBeneficiaryRequest;
import com.banksphere.dto.response.BeneficiaryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BeneficiaryService {

    BeneficiaryDto addBeneficiary(CreateBeneficiaryRequest request);
    Page<BeneficiaryDto> getMyBeneficiaries(Pageable pageable);
    void deleteBeneficiary(Long id);
}