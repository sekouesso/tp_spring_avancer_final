package com.banksphere.service;

import com.banksphere.config.AppProperties;
import com.banksphere.entity.BankAccount;
import com.banksphere.entity.BankTransaction;
import com.banksphere.entity.GeneratedDocument;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class PdfGeneratorService {

    //@Value("${app.upload.dir:./uploads/documents}")
    //private String uploadDir;
    private final AppProperties appProperties;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public PdfGeneratorService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    /**
     * Génère le PDF et le sauvegarde sur disque
     * Retourne le chemin relatif du fichier (à stocker dans GeneratedDocument)
     */
    public String generateAndSavePdf(GeneratedDocument doc) {
        try {
            // Création du dossier si nécessaire
            String uploadDir = appProperties.getDocument().getUploadDir();
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String fullFilePath = uploadDir + "/" + doc.getFileName();
            System.out.println(fullFilePath);
            System.out.println(uploadDir);

            byte[] pdfContent = generatePdfContent(doc);

            // Sauvegarde sur disque
            try (FileOutputStream fos = new FileOutputStream(fullFilePath)) {
                fos.write(pdfContent);
            }

            log.info("PDF sauvegardé avec succès : {}", fullFilePath);
            return "/documents/" + doc.getFileName();   // Chemin relatif à stocker en base

        } catch (Exception e) {
            log.error("Erreur lors de la génération/sauvegarde du PDF pour le document {}", doc.getDocumentNumber(), e);
            throw new RuntimeException("Impossible de générer le PDF", e);
        }
    }

    /**
     * Génère uniquement le contenu PDF (en bytes)
     */
    private byte[] generatePdfContent(GeneratedDocument doc) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 40, 40, 60, 60);
            PdfWriter.getInstance(document, baos);
            document.open();

            addBankHeader(document);

            switch (doc.getDocumentType()) {
                case STATEMENT -> generateStatement(document, doc.getAccount());
                case TRANSFER_RECEIPT -> generateReceipt(document, doc.getTransaction());
                case ACCOUNT_CERTIFICATE -> generateAccountCertificate(document, doc.getAccount());
                default -> generateGenericDocument(document, doc);
            }

            addFooter(document, doc);
            document.close();

            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du contenu PDF", e);
        }
    }

    // ====================== Méthodes privées ======================
    private void addBankHeader(Document document) throws DocumentException {
        Paragraph bankName = new Paragraph("BankSphere", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22));
        bankName.setAlignment(Element.ALIGN_CENTER);
        document.add(bankName);

        Paragraph tagline = new Paragraph("Votre banque digitale de confiance",
                FontFactory.getFont(FontFactory.HELVETICA, 11));
        tagline.setAlignment(Element.ALIGN_CENTER);
        document.add(tagline);
        document.add(new Paragraph(" "));
    }

    private void generateStatement(Document document, BankAccount account) throws DocumentException {
        if (account == null) return;

        Paragraph title = new Paragraph("RELEVÉ DE COMPTE", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16));
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        document.add(new Paragraph(" "));

        document.add(new Paragraph("Numéro de compte : " + account.getAccountNumber()));
        document.add(new Paragraph("Type : " + account.getType()));
        document.add(new Paragraph("Solde actuel : " + account.getBalance() + " XOF"));
        document.add(new Paragraph("Date d'édition : " + LocalDateTime.now().format(DATE_FORMAT)));
    }

    private void generateReceipt(Document document, BankTransaction transaction) throws DocumentException {
        if (transaction == null) return;

        Paragraph title = new Paragraph("REÇU DE VIREMENT", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16));
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        document.add(new Paragraph(" "));

        document.add(new Paragraph("Référence : " + transaction.getReference()));
        document.add(new Paragraph("Date : " + transaction.getExecutedAt().format(DATE_FORMAT)));
        document.add(new Paragraph("Montant : " + transaction.getAmount() + " XOF"));
        document.add(new Paragraph("Frais : " + transaction.getFeeAmount() + " XOF"));
        document.add(new Paragraph("Motif : " + transaction.getReason()));
    }

    private void generateAccountCertificate(Document document, BankAccount account) throws DocumentException {
        if (account == null) return;
        document.add(new Paragraph("ATTESTATION DE COMPTE", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
        document.add(new Paragraph("Le compte " + account.getAccountNumber() + " est actif au " + LocalDateTime.now().format(DATE_FORMAT)));
    }

    private void generateGenericDocument(Document document, GeneratedDocument doc) throws DocumentException {
        document.add(new Paragraph("DOCUMENT : " + doc.getDocumentType(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
        document.add(new Paragraph("Numéro : " + doc.getDocumentNumber()));
    }

    private void addFooter(Document document, GeneratedDocument doc) throws DocumentException {
        Paragraph footer = new Paragraph(
                "Document n° " + doc.getDocumentNumber() + " - Généré le " + LocalDateTime.now().format(DATE_FORMAT),
                FontFactory.getFont(FontFactory.HELVETICA, 9));
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);
    }

    /**
     * Méthode de test pour le Health Indicator
     */
    public boolean testPdfGeneration() {
        try {
            // Test léger : on vérifie juste que le service peut créer un document vide
            byte[] testPdf = generatePdfContentForTest();
            return testPdf != null && testPdf.length > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private byte[] generatePdfContentForTest() {
        // Petit test minimal pour vérifier OpenPDF
        try (java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream()) {
            com.lowagie.text.Document doc = new com.lowagie.text.Document();
            com.lowagie.text.pdf.PdfWriter.getInstance(doc, baos);
            doc.open();
            doc.add(new com.lowagie.text.Paragraph("Test PDF - BankSphere"));
            doc.close();
            return baos.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }

}