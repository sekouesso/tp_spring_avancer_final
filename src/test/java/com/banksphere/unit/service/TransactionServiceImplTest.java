package com.banksphere.unit.service;

import com.banksphere.dto.request.TransferRequest;
import com.banksphere.dto.response.BankTransactionDto;
import com.banksphere.service.impl.TransactionServiceImpl;
import com.banksphere.service.NotificationService;
import com.banksphere.service.OtpChallengeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock private NotificationService notificationService;
    @Mock private OtpChallengeService otpChallengeService;
    @InjectMocks private TransactionServiceImpl transactionService;

    @Test
    @WithMockUser(username = "client1@banksphere.com", roles = {"CLIENT"})
    void createTransfer_Success() {
        TransferRequest request = new TransferRequest();
        request.setSourceAccountNumber("CUR-00001");
        request.setTargetAccountNumberOrBeneficiaryId("CUR-00002");
        request.setAmount(new BigDecimal("1500"));
        request.setExternal(false);

        BankTransactionDto result = transactionService.createTransfer(request);

        assertNotNull(result);
        verify(notificationService).sendNotificationAsync(anyLong(), anyString(), anyString(), any(), any());
    }
}