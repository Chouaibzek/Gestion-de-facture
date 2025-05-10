package esi.gestion.model;

import java.io.File;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import java.awt.image.BufferedImage;

public class FactureScanner {
    private ITesseract tesseract;

    public FactureScanner() {
        // Initialisation de Tesseract OCR
        tesseract = new Tesseract();
        // Définir le chemin vers les données de Tesseract (à adapter selon votre installation)
        tesseract.setDatapath("C:/Program Files/Tesseract-OCR/tessdata");
        // Définir la langue française
        tesseract.setLanguage("fra");
    }

    public Facture scanFacture(String pdfPath) throws IOException, TesseractException {
        File pdfFile = new File(pdfPath);
        Facture facture = new Facture();

        // Charger le document PDF
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);

            // Convertir chaque page en image et l'analyser
            for (int page = 0; page < document.getNumberOfPages(); page++) {
                BufferedImage image = pdfRenderer.renderImageWithDPI(page, 300);

                // Reconnaissance de texte avec Tesseract
                String text = tesseract.doOCR(image);

                // Extraire les informations de la facture
                extractInformation(text, facture);
            }
        }

        return facture;
    }

    private void extractInformation(String text, Facture facture) {
        // Extraction du fournisseur
        Pattern fournisseurPattern = Pattern.compile("(?i)fournisseur\\s*:\\s*([^\\n]+)");
        Matcher fournisseurMatcher = fournisseurPattern.matcher(text);
        if (fournisseurMatcher.find()) {
            facture.setFournisseur(fournisseurMatcher.group(1).trim());
        }

        // Extraction du montant
        Pattern montantPattern = Pattern.compile("(?i)montant\\s*(?:total)?\\s*:?\\s*(\\d+[.,]\\d+)");
        Matcher montantMatcher = montantPattern.matcher(text);
        if (montantMatcher.find()) {
            String montantStr = montantMatcher.group(1).replace(",", ".");
            facture.setMontant(Double.parseDouble(montantStr));
        }

        // Extraction de la date
        Pattern datePattern = Pattern.compile("(?i)date\\s*:?\\s*(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})");
        Matcher dateMatcher = datePattern.matcher(text);
        if (dateMatcher.find()) {
            facture.setDate(dateMatcher.group(1).trim());
        }

        // Extraction de l'adresse du fournisseur
        Pattern adressePattern = Pattern.compile("(?i)adresse\\s*:?\\s*([^\\n]+)");
        Matcher adresseMatcher = adressePattern.matcher(text);
        if (adresseMatcher.find()) {
            facture.setAdresseFournisseur(adresseMatcher.group(1).trim());
        }

        // Extraction de l'ID de la facture
        Pattern idPattern = Pattern.compile("(?i)facture\\s+n°\\s*:\\s*(\\S+)");
        Matcher idMatcher = idPattern.matcher(text);
        if (idMatcher.find()) {
            facture.setIdFacture(idMatcher.group(1).trim());
        }

        // Extraction de la TVA
        Pattern tvaPattern = Pattern.compile("(?i)TVA\\s*(?:\\(\\s*\\d+\\s*%\\s*\\))?\\s*:?\\s*(\\d+[.,]\\d+)");
        Matcher tvaMatcher = tvaPattern.matcher(text);
        if (tvaMatcher.find()) {
            String tvaStr = tvaMatcher.group(1).replace(",", ".");
            facture.setTva(Double.parseDouble(tvaStr));
        }
    }
}
