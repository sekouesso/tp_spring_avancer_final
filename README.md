# BankSphere - Application Bancaire Spring Boot

**TP Final Spring Framework**  
Projet fil rouge : digitalisation robuste d’une banque

---

## Technologies utilisées

- **Java 17** + **Spring Boot 3**
- JPA / Hibernate + Spring Data
- PostgreSQL + **Flyway** (migrations)
- Spring Security + JWT (cookies HttpOnly + Refresh Token)
- AOP pour l’audit
- OpenPDF pour la génération de documents
- Bean Validation + @ControllerAdvice
- Tests unitaires, d’intégration et de sécurité

---

## Installation & Lancement

### 1. Base de données
```bash
docker-compose up -d   # PostgreSQL

mvn spring-boot:run -Dspring.profiles.active=dev
```
