package com.banksphere.controller;

import com.banksphere.dto.request.TransactionSearchDto;
import com.banksphere.dto.request.TransferRequest;
import com.banksphere.dto.response.BankTransactionDto;
import com.banksphere.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    @Operation(summary = "Créer un virement",
            description = "Nécessite un cookie JWT valide",
            security = @SecurityRequirement(name = "jwt-cookie"))
    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<BankTransactionDto> createTransfer(@Valid @RequestBody TransferRequest request) {
        BankTransactionDto dto = transactionService.createTransfer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('CLIENT', 'AGENT', 'ADMIN')")
    public ResponseEntity<Page<BankTransactionDto>> searchTransactions(
            @ModelAttribute TransactionSearchDto searchDto, Pageable pageable) {
        return ResponseEntity.ok(transactionService.searchTransactions(searchDto, pageable));
    }
}