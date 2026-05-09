package com.banksphere.repository;
import com.banksphere.entity.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> , JpaSpecificationExecutor<CustomerProfile> {

    Optional<CustomerProfile> findByUserEmail(String email);
}
