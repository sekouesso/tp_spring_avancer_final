package com.banksphere.integration;

import com.banksphere.dto.request.TransferRequest;
import com.banksphere.dto.response.BankTransactionDto;
import com.banksphere.repository.BankAccountRepository;
import com.banksphere.repository.BankTransactionRepository;
import com.banksphere.service.TransactionService;
import com.banksphere.service.impl.TransactionServiceImpl;
import com.banksphere.util.SecurityUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class TransactionServiceImplTest {

    @InjectMocks
    private TransactionServiceImpl transactionService;

    @Mock
    private BankAccountRepository accountRepository;

    @Mock
    private BankTransactionRepository transactionRepository;

    @Mock
    private SecurityUtils securityUtils;

    @Test
    void createTransfer_ShouldWork() {
        var auth = new UsernamePasswordAuthenticationToken(
                "client1@banksphere.com", // email connecté
                null,
                List.of() // roles si besoin
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
        TransferRequest request = new TransferRequest();
        request.setSourceAccountNumber("CUR-00001");
        request.setTargetAccountNumberOrBeneficiaryId("CUR-00002");
        request.setAmount(new BigDecimal("1500"));
        request.setExternal(false);
        request.setReason("Test integration");

        BankTransactionDto result = transactionService.createTransfer(request);

        assertNotNull(result);
        assertNotNull(result.reference());
        assertTrue(result.amount().compareTo(BigDecimal.ZERO) > 0);
        System.out.println("✅ Virement réussi avec référence : " + result.reference());
    }
}