package com.banksphere.controller;

import com.banksphere.dto.request.AccountSearchDto;
import com.banksphere.dto.response.AccountDto;
import com.banksphere.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENT', 'AGENT', 'ADMIN')")
    public ResponseEntity<Page<AccountDto>> getMyAccounts(Pageable pageable) {
        return ResponseEntity.ok(accountService.getMyAccounts(pageable));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    public ResponseEntity<Page<AccountDto>> searchAccounts(@ModelAttribute AccountSearchDto searchDto, Pageable pageable) {
        return ResponseEntity.ok(accountService.searchAccounts(searchDto, pageable));
    }
}