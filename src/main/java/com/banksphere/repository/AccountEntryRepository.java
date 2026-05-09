package com.banksphere.repository;
import com.banksphere.entity.AccountEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;

public interface AccountEntryRepository extends JpaRepository<AccountEntry, Long>, JpaSpecificationExecutor<AccountEntry> {

    List<AccountEntry> findByAccountIdOrderByEntryDateDesc(Long accountId);
}