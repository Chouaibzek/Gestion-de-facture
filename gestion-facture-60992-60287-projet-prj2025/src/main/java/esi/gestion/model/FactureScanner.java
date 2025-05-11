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

/**
 * A class for scanning and extracting information from invoice PDF files.
 * Uses Tesseract OCR to convert PDF images to text and extract relevant invoice data.
 */
public class FactureScanner {
    private ITesseract tesseract;

    /**
     * Constructor that initializes the Tesseract OCR engine.
     * Sets up the path to Tesseract data files and configures the language to French.
     */
    public FactureScanner() {
        // Initialize Tesseract OCR
        tesseract = new Tesseract();
        // Set the path to Tesseract data (adapt according to your installation)
        tesseract.setDatapath("C:/Program Files/Tesseract-OCR/tessdata");
        // Set French language
        tesseract.setLanguage("fra");
    }

    /**
     * Scans a PDF invoice and extracts its information.
     * 
     * @param pdfPath The file path to the PDF invoice
     * @return A Facture object containing the extracted invoice information
     * @throws IOException If there is an error reading the PDF file
     * @throws TesseractException If there is an error during OCR processing
     */
    public Facture scanFacture(String pdfPath) throws IOException, TesseractException {
        File pdfFile = new File(pdfPath);
        Facture facture = new Facture();

        // Load the PDF document
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);

            // Convert each page to an image and analyze it
            for (int page = 0; page < document.getNumberOfPages(); page++) {
                BufferedImage image = pdfRenderer.renderImageWithDPI(page, 300);

                // Perform text recognition with Tesseract
                String text = tesseract.doOCR(image);

                // Extract invoice information
                extractInformation(text, facture);
            }
        }

        return facture;
    }

    /**
     * Extracts invoice information from the OCR-processed text.
     * Uses regular expressions to find and extract supplier name, amount, date, address, invoice ID, and VAT.
     * 
     * @param text The OCR-processed text from the invoice
     * @param facture The Facture object to populate with extracted information
     */
    private void extractInformation(String text, Facture facture) {
        // Extract supplier name
        Pattern fournisseurPattern = Pattern.compile("(?i)fournisseur\\s*:\\s*([^\\n]+)");
        Matcher fournisseurMatcher = fournisseurPattern.matcher(text);
        if (fournisseurMatcher.find()) {
            facture.setFournisseur(fournisseurMatcher.group(1).trim());
        }

        // Extract amount
        Pattern montantPattern = Pattern.compile("(?i)montant\\s*(?:total)?\\s*:?\\s*(\\d+[.,]\\d+)");
        Matcher montantMatcher = montantPattern.matcher(text);
        if (montantMatcher.find()) {
            String montantStr = montantMatcher.group(1).replace(",", ".");
            facture.setMontant(Double.parseDouble(montantStr));
        }

        // Extract date
        Pattern datePattern = Pattern.compile("(?i)date\\s*:?\\s*(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})");
        Matcher dateMatcher = datePattern.matcher(text);
        if (dateMatcher.find()) {
            facture.setDate(dateMatcher.group(1).trim());
        }

        // Extract supplier address
        Pattern adressePattern = Pattern.compile("(?i)adresse\\s*:?\\s*([^\\n]+)");
        Matcher adresseMatcher = adressePattern.matcher(text);
        if (adresseMatcher.find()) {
            facture.setAdresseFournisseur(adresseMatcher.group(1).trim());
        }

        // Extract invoice ID
        Pattern idPattern = Pattern.compile("(?i)facture\\s+n°\\s*:\\s*(\\S+)");
        Matcher idMatcher = idPattern.matcher(text);
        if (idMatcher.find()) {
            facture.setIdFacture(idMatcher.group(1).trim());
        }

        // Extract VAT
        Pattern tvaPattern = Pattern.compile("(?i)TVA\\s*(?:\\(\\s*\\d+\\s*%\\s*\\))?\\s*:?\\s*(\\d+[.,]\\d+)");
        Matcher tvaMatcher = tvaPattern.matcher(text);
        if (tvaMatcher.find()) {
            String tvaStr = tvaMatcher.group(1).replace(",", ".");
            facture.setTva(Double.parseDouble(tvaStr));
        }
    }
}
