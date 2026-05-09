package com.banksphere.controller;

import com.banksphere.dto.response.GeneratedDocumentDto;
import com.banksphere.service.GeneratedDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.FileInputStream;
import java.io.FileNotFoundException;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final GeneratedDocumentService documentService;

    // ====================== GÉNÉRATION ======================
    @PostMapping("/statement/{accountNumber}")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<GeneratedDocumentDto> generateStatement(@PathVariable String accountNumber) {
        GeneratedDocumentDto dto = documentService.generateAccountStatement(accountNumber);
        return ResponseEntity.status(201).body(dto);
    }

    @PostMapping("/receipt/{transactionId}")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<GeneratedDocumentDto> generateReceipt(@PathVariable Long transactionId) {
        GeneratedDocumentDto dto = documentService.generateTransferReceipt(transactionId);
        return ResponseEntity.status(201).body(dto);
    }

    // ====================== LISTE DES DOCUMENTS ======================
    @GetMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Page<GeneratedDocumentDto>> getMyDocuments(Pageable pageable) {
        return ResponseEntity.ok(documentService.getMyDocuments(pageable));
    }

    // ====================== TÉLÉCHARGEMENT / IMPRESSION PDF ======================
    @GetMapping("/{id}/pdf")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<InputStreamResource> downloadPdf(@PathVariable Long id) throws FileNotFoundException {
        GeneratedDocumentDto dto = documentService.getDocumentById(id);

        // Chemin complet du fichier sur disque
        String fullPath = System.getProperty("user.dir") + dto.storagePath().replace("/documents/", "/uploads/documents/");

        FileInputStream fileInputStream = new FileInputStream(fullPath);

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + dto.fileName() + "\""); // "inline" pour imprimer directement
        // headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + dto.fileName() + "\""); // Pour forcer le téléchargement

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(fileInputStream));
    }



}