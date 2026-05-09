package com.banksphere.repository;

import aj.org.objectweb.asm.commons.Remapper;
import com.banksphere.entity.GeneratedDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface GeneratedDocumentRepository extends JpaRepository<GeneratedDocument, Long> , JpaSpecificationExecutor<GeneratedDocument> {
    Page<GeneratedDocument> findByOwnerEmail(String email, Pageable pageable);
}
