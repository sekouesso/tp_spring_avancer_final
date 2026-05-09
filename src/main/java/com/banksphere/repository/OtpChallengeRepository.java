package com.banksphere.repository;

import com.banksphere.entity.OtpChallenge;
import com.banksphere.enums.OtpPurpose;
import com.banksphere.enums.OtpStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface OtpChallengeRepository extends JpaRepository<OtpChallenge, Long>, JpaSpecificationExecutor<OtpChallenge> {

    Optional<OtpChallenge> findByUserEmailAndPurposeAndStatus(String user_email, OtpPurpose purpose, OtpStatus status);
    Optional<OtpChallenge> findByUserIdAndPurposeAndStatus(
            Long userId, OtpPurpose purpose, OtpStatus status);

    @Modifying
    @Transactional
    @Query("UPDATE OtpChallenge o SET o.status = 'REVOKED' " +
            "WHERE o.user.id = :userId AND o.purpose = :purpose AND o.status = 'SENT'")
    void revokeAllActiveByUserAndPurpose(Long userId, OtpPurpose purpose);

}
