package com.banksphere.donne;

import com.banksphere.entity.*;
import com.banksphere.enums.*;
import com.banksphere.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final AgencyRepository agencyRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final BankAccountRepository bankAccountRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final BankTransactionRepository transactionRepository;
    private final AuditLogRepository auditLogRepository;
    private final NotificationRepository notificationRepository;
    private final GeneratedDocumentRepository generatedDocumentRepository;
    private final SystemSettingRepository systemSettingRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        System.out.println("🚀 Démarrage du DataInitializer complet...");

        // ====================== 1. ROLES ======================
        Role clientRole = createRoleIfNotExists("CLIENT", "Client");
        Role agentRole = createRoleIfNotExists("AGENT", "Agent Bancaire");
        Role adminRole = createRoleIfNotExists("ADMIN", "Administrateur");

        // ====================== 2. AGENCE ======================
        Agency agency = createAgency();

        // ====================== 3. UTILISATEURS ======================
        User admin = createUser("admin@banksphere.com", "Admin", "Super", "22170000001", "admin123", adminRole, UserStatus.ACTIVE, "ADM-00001", agency);
        User client1 = createUser("client1@banksphere.com", "Kodjo", "Ablam", "22170000002", "client123", clientRole, UserStatus.ACTIVE, "CLI-00001", agency);
        User client2 = createUser("client2@banksphere.com", "Afi", "Abla", "22170000003", "client123", clientRole, UserStatus.ACTIVE, "CLI-00002", agency);
        User agent = createUser("agent@banksphere.com", "Abalo", "Yao", "22170000004", "agent123", agentRole, UserStatus.ACTIVE, "AGENT-00001", agency);
        // ====================== 4. PROFILS CLIENTS ======================
        CustomerProfile profile1 = createCustomerProfile(client1);
        CustomerProfile profile2 = createCustomerProfile(client2);

        // ====================== 5. COMPTES BANCAIRES ======================
        BankAccount acc1 = createBankAccount(profile1, "CUR-00001", AccountType.CURRENT, new BigDecimal("2500000"));
        BankAccount acc2 = createBankAccount(profile1, "SAV-00001", AccountType.SAVINGS, new BigDecimal("1200000"));
        BankAccount acc3 = createBankAccount(profile2, "CUR-00002", AccountType.CURRENT, new BigDecimal("980000"));

        // ====================== 6. BÉNÉFICIAIRES ======================
        Beneficiary ben1 = createBeneficiary(profile1, "Frère Jean", "1234567890", "Ecobank");
        Beneficiary ben2 = createBeneficiary(profile1, "Sœur Akoua", "9876543210", "Orabank");

        // ====================== 7. TRANSACTIONS DE DÉMO ======================
        createDemoInternalTransaction(acc1, acc3);
        createDemoExternalTransaction(acc1, ben1);

        // ====================== 8. NOTIFICATIONS ======================
        createDemoNotifications(client1);

        // ====================== 9. DOCUMENTS GÉNÉRÉS ======================
        createDemoDocuments(client1, acc1);

        // ====================== 10. AUDIT LOGS ======================
        createDemoAuditLogs(admin, client1);

        // ====================== 11. PARAMÈTRES MÉTIER ======================
        createSystemSettings();

        System.out.println("✅ DataInitializer terminé avec succès ! Toutes les entités sont enrichies.");
    }

    // ====================== MÉTHODES UTILITAIRES ======================
    private Role createRoleIfNotExists(String name, String label) {
        return roleRepository.findByName(name).orElseGet(() -> {
            Role r = new Role();
            r.setName(name);
            r.setLabel(label);
            r.setSystemRole(true);
            return roleRepository.save(r);
        });
    }

    private Agency createAgency() {
        return agencyRepository.findByCode("AG001").orElseGet(() -> {
            Agency a = new Agency();
            a.setCode("AG001");
            a.setName("Agence Centrale Lomé");
            a.setPhone("22210000");
            a.setEmail("contact@banksphere.tg");
            a.setStatus(AgencyStatus.ACTIVE);
            a.setOpenedAt(LocalDate.now().minusYears(6));
            return agencyRepository.save(a);
        });
    }

    private User createUser(String email, String firstName, String lastName, String phoneNumber,
                            String rawPassword, Role role, UserStatus status,
                            String customerNumber, Agency agency) {

        return userRepository.findByEmail(email)
                .orElseGet(() -> {
                    User u = new User();
                    u.setCustomerNumber(customerNumber);
                    u.setFirstName(firstName);
                    u.setLastName(lastName);
                    u.setEmail(email);
                    u.setPhoneNumber(phoneNumber);           // ← Téléphone unique maintenant
                    u.setPasswordHash(passwordEncoder.encode(rawPassword));
                    u.setStatus(status);
                    u.setAgency(agency);
                    u.getRoles().add(role);
                    return userRepository.save(u);
                });
    }
    private CustomerProfile createCustomerProfile(User user) {
        return customerProfileRepository.findByUserEmail(user.getEmail()).orElseGet(() -> {
            CustomerProfile p = new CustomerProfile();
            p.setUser(user);
            p.setSegment(CustomerSegment.STANDARD);
            p.setProfession("Salarié");
            p.setMonthlyIncome(new BigDecimal("650000"));
            p.setRiskLevel(RiskLevel.LOW);
            return customerProfileRepository.save(p);
        });
    }

    private BankAccount createBankAccount(CustomerProfile profile, String accountNumber, AccountType type, BigDecimal balance) {
        return bankAccountRepository.findByAccountNumber(accountNumber).orElseGet(() -> {
            BankAccount a = new BankAccount();
            a.setAccountNumber(accountNumber);
            a.setIban("TG" + accountNumber);
            a.setType(type);
            a.setCurrency("XOF");
            a.setBalance(balance);
            a.setAvailableBalance(balance);
            a.setStatus(AccountStatus.ACTIVE);
            a.setOpenedAt(LocalDateTime.now().minusMonths(8));
            a.setCustomer(profile);
            return bankAccountRepository.save(a);
        });
    }

    private Beneficiary createBeneficiary(CustomerProfile owner, String label, String accountNumber, String bankName) {
        Beneficiary b = new Beneficiary();
        b.setLabel(label);
        b.setBeneficiaryType(BeneficiaryType.EXTERNAL);
        b.setAccountNumber(accountNumber);
        b.setBankName(bankName);
        b.setStatus(BeneficiaryStatus.ACTIVE);
        b.setOwner(owner);
        return beneficiaryRepository.save(b);
    }

    private void createDemoInternalTransaction(BankAccount source, BankAccount target) {
        BankTransaction t = new BankTransaction();
        t.setReference("TRF-INT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        t.setType(TransactionType.TRANSFER_INTERNAL);
        t.setAmount(new BigDecimal("150000"));
        t.setFeeAmount(BigDecimal.ZERO);
        t.setNetAmount(new BigDecimal("150000"));
        t.setCurrency("XOF");
        t.setStatus(TransactionStatus.SUCCESS);
        t.setReason("Paiement loyer");
        t.setExecutedAt(LocalDateTime.now().minusDays(3));
        t.setSourceAccount(source);
        t.setTargetAccount(target);
        t.setInitiatedBy(source.getCustomer().getUser());
        transactionRepository.save(t);
    }

    private void createDemoExternalTransaction(BankAccount source, Beneficiary beneficiary) {
        BankTransaction t = new BankTransaction();
        t.setReference("TRF-EXT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        t.setType(TransactionType.TRANSFER_EXTERNAL);
        t.setAmount(new BigDecimal("75000"));
        t.setFeeAmount(new BigDecimal("500"));
        t.setNetAmount(new BigDecimal("74500"));
        t.setCurrency("XOF");
        t.setStatus(TransactionStatus.SUCCESS);
        t.setReason("Aide familiale");
        t.setExecutedAt(LocalDateTime.now().minusDays(1));
        t.setSourceAccount(source);
        t.setBeneficiary(beneficiary);
        t.setInitiatedBy(source.getCustomer().getUser());
        transactionRepository.save(t);
    }

    private void createDemoNotifications(User user) {
        Notification n = new Notification();
        n.setChannel(NotificationChannel.SMS);
        n.setSubject("Virement réussi");
        n.setMessage("Votre virement de 150000 XOF a été exécuté avec succès.");
        n.setStatus(NotificationStatus.SENT);
        n.setSentAt(LocalDateTime.now().minusHours(2));
        n.setRecipient(user);
        notificationRepository.save(n);
    }

    private void createDemoDocuments(User user, BankAccount account) {
        GeneratedDocument doc = new GeneratedDocument();
        doc.setDocumentNumber("REL-20260409-001");
        doc.setDocumentType(DocumentType.STATEMENT);
        doc.setFileName("releve-avril-2026.pdf");
        doc.setStoragePath("/documents/releves/REL-20260409-001.pdf");
        doc.setMimeType("application/pdf");
        doc.setGeneratedAt(LocalDateTime.now().minusDays(5));
        doc.setGeneratedBy(user);
        doc.setOwner(user);
        doc.setAccount(account);
        generatedDocumentRepository.save(doc);
    }

    private void createDemoAuditLogs(User admin, User client) {
        AuditLog log1 = new AuditLog();
        log1.setEventDate(LocalDateTime.now().minusHours(4));
        log1.setAction("LOGIN_USER");
        log1.setResult(AuditResult.SUCCESS);
        log1.setModule("AUTH");
        log1.setDetails("Connexion réussie");
        log1.setActor(admin);
        log1.setIpAddress("192.168.1.100");
        auditLogRepository.save(log1);

        AuditLog log2 = new AuditLog();
        log2.setEventDate(LocalDateTime.now().minusHours(6));
        log2.setAction("CREATE_TRANSFER");
        log2.setResult(AuditResult.SUCCESS);
        log2.setModule("TRANSACTION");
        log2.setDetails("Virement de 150000 XOF effectué");
        log2.setActor(client);
        log2.setIpAddress("192.168.1.45");
        auditLogRepository.save(log2);
    }

    private void createSystemSettings() {
        createSettingIfNotExists("DAILY_TRANSFER_LIMIT", "5000000", "Plafond journalier de virement");
        createSettingIfNotExists("TRANSFER_FEE_PERCENT", "0.5", "Frais de virement en %");
        createSettingIfNotExists("MIN_BALANCE_ALERT", "10000", "Seuil d'alerte solde faible");
        createSettingIfNotExists("FEATURE_EXTERNAL_TRANSFER_ENABLED", "true", "Activation des virements externes");
    }

    private void createSettingIfNotExists(String key, String value, String description) {
        systemSettingRepository.findBySettingKey(key).orElseGet(() -> {
            SystemSetting s = new SystemSetting();
            s.setSettingKey(key);
            s.setSettingValue(value);
            s.setValueType(SettingValueType.STRING);
            s.setDescription(description);
            s.setEditable(true);
            return systemSettingRepository.save(s);
        });
    }
}