package com.banksphere.service;

import com.banksphere.dto.response.GeneratedDocumentDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GeneratedDocumentService {

    /**
     * Génère un relevé de compte (PDF simulé)
     */
    GeneratedDocumentDto generateAccountStatement(String accountNumber);

    /**
     * Génère un reçu de virement
     */
    GeneratedDocumentDto generateTransferReceipt(Long transactionId);

    /**
     * Liste les documents de l'utilisateur connecté
     */
    Page<GeneratedDocumentDto> getMyDocuments(Pageable pageable);

    /**
     * Récupère un document par son ID (avec contrôle d'accès)
     */
    GeneratedDocumentDto getDocumentById(Long id);
}