package esi.gestion.model;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import esi.gestion.model.dto.FactureDto;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.TesseractException;

/**
 * Unit tests for the FactureScanner class
 */
public class FactureScannerTest {

    private FactureScanner factureScanner;

    @BeforeEach
    public void setUp() {
        factureScanner = new FactureScanner();
    }

    /**
     * Test for FactureScanner constructor
     */
    @Test
    public void testFactureScannerCreation() {
        assertNotNull(factureScanner, "FactureScanner should be created successfully");
        
        // Verify that the tesseract field is initialized
        try {
            Field tesseractField = FactureScanner.class.getDeclaredField("tesseract");
            tesseractField.setAccessible(true);
            ITesseract tesseract = (ITesseract) tesseractField.get(factureScanner);
            assertNotNull(tesseract, "Tesseract field should be initialized");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Could not access tesseract field: " + e.getMessage());
        }
    }

    /**
     * Test the scanFacture method for file not found
     */
    @Test
    public void testScanFactureFileNotFound() {
        // Test with non-existent file
        File nonExistentFile = new File("non_existent_file.pdf");
        assertThrows(IOException.class, () -> {
            factureScanner.scanFacture(nonExistentFile.getAbsolutePath());
        }, "Should throw IOException for non-existent file");
    }
    
    /**
     * Test the extractInformation method directly using reflection
     */
    @Test
    public void testExtractInformation() throws NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        // Access the private extractInformation method
        Method extractInformationMethod = FactureScanner.class.getDeclaredMethod("extractInformation", String.class, Facture.class);
        extractInformationMethod.setAccessible(true);
        
        // Test case with supplier name
        String text1 = "Fournisseur: Test Company\nMontant: 123.45\nDate: 01/02/2023\nAdresse: 123 Test St\nFacture n°: ABC123\nTVA: 21.0";
        Facture facture1 = new Facture();
        extractInformationMethod.invoke(factureScanner, text1, facture1);
        
        assertEquals("Test Company", facture1.getFournisseur(), "Should extract supplier name");
        assertEquals(123.45, facture1.getMontant(), 0.001, "Should extract amount");
        assertEquals("01/02/2023", facture1.getDate(), "Should extract date");
        assertEquals("123 Test St", facture1.getAdresseFournisseur(), "Should extract address");
        assertEquals("ABC123", facture1.getIdFacture(), "Should extract invoice ID");
        assertEquals(21.0, facture1.getTva(), 0.001, "Should extract VAT");
        
        // Test with different format and comma separators
        String text2 = "FOURNISSEUR : Another Corp\nMontant total : 678,90\nDate: 15/03/2023\nADRESSE: 456 Business Ave\nFacture n°: XYZ789\nTVA (20 %): 19,60";
        Facture facture2 = new Facture();
        extractInformationMethod.invoke(factureScanner, text2, facture2);
        
        assertEquals("Another Corp", facture2.getFournisseur(), "Should extract supplier with different formatting");
        assertEquals(678.90, facture2.getMontant(), 0.001, "Should extract amount with comma separator");
        assertEquals("15/03/2023", facture2.getDate(), "Should extract date");
        assertEquals("456 Business Ave", facture2.getAdresseFournisseur(), "Should extract address with different formatting");
        assertEquals("XYZ789", facture2.getIdFacture(), "Should extract invoice ID");
        assertEquals(19.60, facture2.getTva(), 0.001, "Should extract VAT with comma separator");
        
        // Test with missing information
        String textWithMissingInfo = "Some random text without any invoice information";
        Facture facture3 = new Facture();
        extractInformationMethod.invoke(factureScanner, textWithMissingInfo, facture3);
        
        assertNull(facture3.getFournisseur(), "Should not extract supplier when not present");
        assertEquals(0.0, facture3.getMontant(), 0.001, "Should not extract amount when not present");
        assertNull(facture3.getDate(), "Should not extract date when not present");
        assertNull(facture3.getAdresseFournisseur(), "Should not extract address when not present");
        assertNull(facture3.getIdFacture(), "Should not extract invoice ID when not present");
        assertEquals(0.0, facture3.getTva(), 0.001, "Should not extract VAT when not present");
    }
    
    /**
     * Test extraction of different date formats
     */
    @Test
    public void testExtractDifferentDateFormats() throws NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        Method extractInformationMethod = FactureScanner.class.getDeclaredMethod("extractInformation", String.class, Facture.class);
        extractInformationMethod.setAccessible(true);
        
        // Test different date formats
        String textWithDateFormat1 = "Date: 01/02/2023";
        Facture facture1 = new Facture();
        extractInformationMethod.invoke(factureScanner, textWithDateFormat1, facture1);
        assertEquals("01/02/2023", facture1.getDate(), "Should extract date in format dd/mm/yyyy");
        
        String textWithDateFormat2 = "Date: 01-02-2023";
        Facture facture2 = new Facture();
        extractInformationMethod.invoke(factureScanner, textWithDateFormat2, facture2);
        assertEquals("01-02-2023", facture2.getDate(), "Should extract date in format dd-mm-yyyy");
    }
    
    /**
     * Test extraction with partial information
     */
    @Test
    public void testExtractPartialInformation() throws NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        Method extractInformationMethod = FactureScanner.class.getDeclaredMethod("extractInformation", String.class, Facture.class);
        extractInformationMethod.setAccessible(true);
        
        // Only supplier and amount
        String textPartial1 = "Fournisseur: Partial Test\nMontant: 50.75";
        Facture facturePartial1 = new Facture();
        extractInformationMethod.invoke(factureScanner, textPartial1, facturePartial1);
        
        assertEquals("Partial Test", facturePartial1.getFournisseur(), "Should extract supplier name");
        assertEquals(50.75, facturePartial1.getMontant(), 0.001, "Should extract amount");
        assertNull(facturePartial1.getDate(), "Date should be null");
        
        // Only date and VAT
        String textPartial2 = "Date: 10/10/2023\nTVA: 10.5";
        Facture facturePartial2 = new Facture();
        extractInformationMethod.invoke(factureScanner, textPartial2, facturePartial2);
        
        assertNull(facturePartial2.getFournisseur(), "Supplier should be null");
        assertEquals(0.0, facturePartial2.getMontant(), 0.001, "Amount should be 0");
        assertEquals("10/10/2023", facturePartial2.getDate(), "Should extract date");
        assertEquals(10.5, facturePartial2.getTva(), 0.001, "Should extract VAT");
    }
    
    /**
     * Test the handling of malformed numeric values
     */
    @Test
    public void testMalformedNumericValues() throws NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        Method extractInformationMethod = FactureScanner.class.getDeclaredMethod("extractInformation", String.class, Facture.class);
        extractInformationMethod.setAccessible(true);
        
        // Test with text that contains malformed or missing numeric values
        String textWithMalformedAmount = "Montant: ABC\nTVA: 21.0";
        Facture facture = new Facture();
        extractInformationMethod.invoke(factureScanner, textWithMalformedAmount, facture);
        
        assertEquals(0.0, facture.getMontant(), 0.001, "Should handle malformed amount");
        assertEquals(21.0, facture.getTva(), 0.001, "Should still extract valid VAT");
    }
}
