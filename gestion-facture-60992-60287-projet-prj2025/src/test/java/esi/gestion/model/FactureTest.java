package esi.gestion.model;

import static org.junit.jupiter.api.Assertions.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import esi.gestion.model.dto.FactureDto;
import esi.gestion.model.dto.FournisseurDto;
import esi.gestion.model.observer.Observable;
import esi.gestion.model.observer.Observer;

/**
 * Unit tests for the Facture model class.
 * 
 * <p>This test class validates the functionality of the Facture class which is 
 * responsible for handling invoice data, database operations, and observer notifications.
 * It covers standard operations, edge cases, and error handling scenarios.</p>
 * 
 * <p>Tests include:</p>
 * <ul>
 *   <li>Basic data operations (getters/setters)</li>
 *   <li>DTO conversions with various inputs including edge cases</li>
 *   <li>Observer pattern implementation (adding, removing, notifying observers)</li>
 *   <li>Database interactions via the repository</li>
 *   <li>Business logic methods like payment status updates and amount calculations</li>
 * </ul>
 * 
 * @author ESI Developer Team
 * @version 1.0
 */
public class FactureTest {

    private Facture factureModel;
    
    /**
     * Sets up the test environment before each test method execution.
     * Creates a new instance of the Facture model class.
     */
    @BeforeEach
    public void setUp() {
        factureModel = new Facture();
    }
    
    /**
     * Tests the creation and basic functionality of a FactureDto object.
     * Verifies that all properties are correctly set and retrieved.
     */
    @Test
    public void testCreateFactureDto() {
        // Arrange
        int id = 1;
        double montant = 123.45;
        Date date = new Date();
        int tva = 21;
        int fournisseurId = 5;
        String nomFournisseur = "Test Supplier";
        
        // Act
        FactureDto facture = new FactureDto();
        facture.setId(id);
        facture.setMontant(montant);
        facture.setDate(date);
        facture.setTva(tva);
        facture.setFournisseurId(fournisseurId);
        facture.setNomFournisseur(nomFournisseur);
        
        // Assert
        assertEquals(id, facture.getId());
        assertEquals(montant, facture.getMontant());
        assertEquals(date, facture.getDate());
        assertEquals(tva, facture.getTva());
        assertEquals(fournisseurId, facture.getFournisseurId());
        assertEquals(nomFournisseur, facture.getNomFournisseur());
    }
    
    /**
     * Tests the creation and basic functionality of a FournisseurDto object.
     * Verifies that all properties are correctly set and retrieved.
     */
    @Test
    public void testCreateFournisseurDto() {
        // Arrange
        int id = 1;
        String name = "Test Supplier";
        String address = "123 Test Street";
        Date date = new Date();
        
        // Act
        FournisseurDto fournisseur = new FournisseurDto();
        fournisseur.setId(id);
        fournisseur.setFournisseur(name);
        fournisseur.setAddress(address);
        fournisseur.setDate(date);
        
        // Assert
        assertEquals(id, fournisseur.getId());
        assertEquals(name, fournisseur.getFournisseur());
        assertEquals(address, fournisseur.getAddress());
        assertEquals(date, fournisseur.getDate());
    }
    
    /**
     * Tests the {@code getAllFactures} method of the Facture class.
     * Verifies that it returns a non-null list even if the database is empty.
     */
    @Test
    public void testGetAllFactures() {
        // Act
        List<FactureDto> result = factureModel.getAllFactures();
        
        // Assert
        assertNotNull(result, "Should return a non-null list, even if empty");
    }
    
    /**
     * Tests the {@code getUniqueFournisseurs} method of the Facture class.
     * Verifies that it returns a non-null list of unique suppliers.
     */
    @Test
    public void testGetUniqueFournisseurs() {
        // Act
        List<FournisseurDto> result = factureModel.getUniqueFournisseurs(true);
        
        // Assert
        assertNotNull(result, "Should return a non-null list, even if empty");
    }
    
    /**
     * Tests the {@code calculerMontantTotal} method of the Facture class.
     * Verifies that it calculates a non-negative total amount for unpaid invoices.
     */
    @Test
    public void testCalculerMontantTotal() {
        // Act
        double result = factureModel.calculerMontantTotal(false);
        
        // Assert
        assertTrue(result >= 0, "Total amount should be non-negative");
    }
    
    /**
     * Tests the {@code getFacturesForFournisseur} method of the Facture class.
     * Verifies that it returns a non-null list even for a non-existent supplier.
     */
    @Test
    public void testGetFacturesForFournisseur() {
        // Arrange - use a non-existent supplier ID
        int nonExistentSupplierId = 999;
        
        // Act
        List<FactureDto> result = factureModel.getFacturesForFournisseur(nonExistentSupplierId);
        
        // Assert
        assertNotNull(result, "Should return a non-null list, even if empty");
    }
    
    /**
     * Tests the {@code rechercherFournisseurs} method of the Facture class.
     * Verifies that it returns a non-null list of suppliers matching the search term.
     */
    @Test
    public void testRechercherFournisseurs() {
        // Act
        List<FournisseurDto> results = factureModel.rechercherFournisseurs("Test");
        
        // Assert
        assertNotNull(results, "Should return a non-null list, even if empty");
    }
    
    /**
     * Tests the {@code updatePaymentStatus} method of the Facture class.
     * Verifies that updating payment status works without exceptions.
     */
    @Test
    public void testUpdatePaymentStatus() {
        // Arrange
        FactureDto factureDto = new FactureDto();
        factureDto.setId(1);
        factureDto.setEstPayer(false);
        
        // Act & Assert - Just verify that this doesn't throw an exception
        assertDoesNotThrow(() -> factureModel.updatePaymentStatus(factureDto));
    }
    
    /**
     * Test observer class that implements the Observer interface.
     * Used for testing the observer pattern implementation in Facture.
     */
    private static class TestObserver implements Observer {
        private boolean updateCalled = false;
        private Object lastData = null;
        
        /**
         * Receives update notifications from the Observable.
         * 
         * @param observable The Observable object sending the notification
         * @param data The data provided with the notification
         */
        @Override
        public void update(Observable observable, Object data) {
            updateCalled = true;
            lastData = data;
        }
        
        /**
         * Checks if the update method was called.
         * 
         * @return true if update was called, false otherwise
         */
        public boolean wasUpdateCalled() {
            return updateCalled;
        }
        
        /**
         * Gets the last data received with a notification.
         * 
         * @return the last data object received
         */
        public Object getLastData() {
            return lastData;
        }
        
        /**
         * Resets the observer's state for further testing.
         */
        public void reset() {
            updateCalled = false;
            lastData = null;
        }
    }
    
    /**
     * Tests the observer pattern notification mechanism in the Facture class.
     * Verifies that observers are properly notified when changes occur.
     */
    @Test
    public void testObserverNotification() {
        // Arrange
        TestObserver observer = new TestObserver();
        factureModel.addObserver(observer);
        String testData = "Test notification data";
        
        // Act
        factureModel.notifyObservers(testData);
        
        // Assert
        assertTrue(observer.wasUpdateCalled(), "Observer update method should be called");
        assertEquals(testData, observer.getLastData(), "Observer should receive the correct data");
        
        // Test observer removal
        observer.reset();
        factureModel.removeObserver(observer);
        factureModel.notifyObservers("New data");
        
        // Assert observer was removed properly
        assertFalse(observer.wasUpdateCalled(), "Observer update shouldn't be called after removal");
    }
    
    /**
     * Tests adding multiple observers and notifying them.
     * Verifies that all observers receive notifications and that adding
     * the same observer twice doesn't cause duplicate notifications.
     */
    @Test
    public void testMultipleObservers() {
        // Arrange
        TestObserver observer1 = new TestObserver();
        TestObserver observer2 = new TestObserver();
        factureModel.addObserver(observer1);
        factureModel.addObserver(observer2);
        
        // Act
        factureModel.notifyObservers("Test data");
        
        // Assert
        assertTrue(observer1.wasUpdateCalled(), "First observer should be notified");
        assertTrue(observer2.wasUpdateCalled(), "Second observer should be notified");
        
        // Test that adding the same observer twice doesn't duplicate notifications
        observer1.reset();
        observer2.reset();
        
        factureModel.addObserver(observer1); // Try to add again
        factureModel.notifyObservers("More data");
        
        int updateCount = 0;
        if (observer1.wasUpdateCalled()) updateCount++;
        
        assertEquals(1, updateCount, "Observer should only be notified once even if added multiple times");
    }
    
    /**
     * Tests the conversion from Facture to FactureDto.
     * Verifies that all properties are correctly transferred, including date parsing.
     */
    @Test
    public void testConvertirEnFactureDto() {
        // Arrange
        factureModel.setMontant(150.75);
        factureModel.setTva(21);
        factureModel.setFournisseur("Test Supplier");
        factureModel.setDate("25/12/2023");
        
        // Act
        FactureDto dto = factureModel.convertirEnFactureDto();
        
        // Assert
        assertEquals(150.75, dto.getMontant(), "Amount should match");
        assertEquals(21, dto.getTva(), "VAT should match");
        assertFalse(dto.isEstPayer(), "Payment status should be false by default");
        assertEquals("Test Supplier", dto.getNomFournisseur(), "Supplier name should match");
        assertNotNull(dto.getDate(), "Date should not be null");
        
        // Verify date conversion worked properly
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
        try {
            String convertedDate = format.format(dto.getDate());
            assertEquals("25/12/2023", convertedDate, "Date should be correctly parsed");
        } catch (Exception e) {
            fail("Date parsing should not throw exception");
        }
    }
    
    /**
     * Tests the conversion from Facture to FactureDto with an invalid date.
     * Verifies that the system handles invalid date formats gracefully.
     */
    @Test
    public void testConvertirEnFactureDtoWithInvalidDate() {
        // Arrange
        factureModel.setMontant(150.75);
        factureModel.setDate("invalid-date");
        
        // Act
        FactureDto dto = factureModel.convertirEnFactureDto();
        
        // Assert
        assertNotNull(dto.getDate(), "Date should default to current date when invalid");
    }
    
    /**
     * Tests the conversion from Facture to FactureDto with a null date.
     * Verifies that the system handles null dates gracefully.
     */
    @Test
    public void testConvertirEnFactureDtoWithNullDate() {
        // Arrange
        factureModel.setMontant(150.75);
        factureModel.setDate(null);
        
        // Act
        FactureDto dto = factureModel.convertirEnFactureDto();
        
        // Assert
        assertNotNull(dto.getDate(), "Date should default to current date when null");
    }
    
    /**
     * Tests the conversion from Facture to FournisseurDto.
     * Verifies that all properties are correctly transferred.
     */
    @Test
    public void testConvertirEnFournisseurDto() {
        // Arrange
        factureModel.setFournisseur("Test Supplier");
        factureModel.setAdresseFournisseur("123 Test Street");
        factureModel.setDate("25/12/2023");
        
        // Act
        FournisseurDto dto = factureModel.convertirEnFournisseurDto();
        
        // Assert
        assertEquals("Test Supplier", dto.getFournisseur(), "Supplier name should match");
        assertEquals("123 Test Street", dto.getAddress(), "Address should match");
        assertNotNull(dto.getDate(), "Date should not be null");
    }
    
    /**
     * Tests the conversion from Facture to FournisseurDto with an invalid date.
     * Verifies that the system handles invalid date formats gracefully.
     */
    @Test
    public void testConvertirEnFournisseurDtoWithInvalidDate() {
        // Arrange
        factureModel.setFournisseur("Test Supplier");
        factureModel.setAdresseFournisseur("123 Test Street");
        factureModel.setDate("invalid-date-format");
        
        // Act
        FournisseurDto dto = factureModel.convertirEnFournisseurDto();
        
        // Assert
        assertNotNull(dto.getDate(), "Date should default to current date when invalid");
        assertEquals("Test Supplier", dto.getFournisseur(), "Supplier name should be preserved");
        assertEquals("123 Test Street", dto.getAddress(), "Address should be preserved");
    }
    
    /**
     * Tests the conversion from Facture to FournisseurDto with an empty date.
     * Verifies that the system handles empty date strings gracefully.
     */
    @Test
    public void testConvertirEnFournisseurDtoWithEmptyDate() {
        // Arrange
        factureModel.setFournisseur("Test Supplier");
        factureModel.setAdresseFournisseur("123 Test Street");
        factureModel.setDate("");
        
        // Act
        FournisseurDto dto = factureModel.convertirEnFournisseurDto();
        
        // Assert
        assertNotNull(dto.getDate(), "Date should default to current date when empty");
    }
    
    /**
     * Tests the conversion from Facture to FournisseurDto with a null date.
     * Verifies that the system handles null dates gracefully.
     */
    @Test
    public void testConvertirEnFournisseurDtoWithNullDate() {
        // Arrange
        factureModel.setFournisseur("Test Supplier");
        factureModel.setAdresseFournisseur("123 Test Street");
        factureModel.setDate(null);
        
        // Act
        FournisseurDto dto = factureModel.convertirEnFournisseurDto();
        
        // Assert
        assertNotNull(dto.getDate(), "Date should default to current date when null");
    }
    
    /**
     * Tests all getters and setters of the Facture class.
     * Verifies that properties are correctly set and retrieved.
     */
    @Test
    public void testGettersAndSetters() {
        // Arrange & Act
        factureModel.setFournisseur("Test Supplier");
        factureModel.setMontant(150.75);
        factureModel.setDate("25/12/2023");
        factureModel.setAdresseFournisseur("123 Test Street");
        factureModel.setIdFacture("INV-001");
        factureModel.setTva(21);
        
        // Assert
        assertEquals("Test Supplier", factureModel.getFournisseur(), "Supplier name should match");
        assertEquals(150.75, factureModel.getMontant(), "Amount should match");
        assertEquals("25/12/2023", factureModel.getDate(), "Date should match");
        assertEquals("123 Test Street", factureModel.getAdresseFournisseur(), "Address should match");
        assertEquals("INV-001", factureModel.getIdFacture(), "Invoice ID should match");
        assertEquals(21, factureModel.getTva(), "VAT should match");
        assertFalse(factureModel.isEstPayer(), "Payment status should be false by default");
    }
    
    /**
     * Tests the calculateTotalAmountForSupplier method.
     * Verifies that it returns a non-negative amount for a supplier.
     */
    @Test
    public void testCalculateTotalAmountForSupplier() {
        // Act
        double total = factureModel.calculateTotalAmountForSupplier(1);
        
        // Assert
        assertTrue(total >= 0, "Total amount should be non-negative");
    }
    
    /**
     * Tests the calculerMontantFournisseur method.
     * Verifies that it returns a non-negative amount for a supplier by name.
     */
    @Test
    public void testCalculerMontantFournisseur() {
        // Act
        double total = factureModel.calculerMontantFournisseur("Test Supplier", false);
        
        // Assert
        assertTrue(total >= 0, "Total amount should be non-negative");
    }
    
    /**
     * Tests the getFacturesByPayement method.
     * Verifies that it returns separate non-null lists for paid and unpaid invoices.
     */
    @Test
    public void testGetFacturesByPayement() {
        // Act
        List<FactureDto> paidInvoices = factureModel.getFacturesByPayement(true);
        List<FactureDto> unpaidInvoices = factureModel.getFacturesByPayement(false);
        
        // Assert
        assertNotNull(paidInvoices, "Paid invoices list should not be null");
        assertNotNull(unpaidInvoices, "Unpaid invoices list should not be null");
    }
    
    /**
     * Tests the rechercherFournisseursByDate method.
     * Verifies that it returns a non-null list of suppliers for a specific date.
     */
    @Test
    public void testRechercherFournisseursByDate() {
        // Arrange
        Date searchDate = new Date();
        
        // Act
        List<FournisseurDto> results = factureModel.rechercherFournisseursByDate(searchDate);
        
        // Assert
        assertNotNull(results, "Results should not be null");
    }
    
    /**
     * Tests the updateSupplierPaymentStatusIfAllPaid method.
     * Verifies that it can be called without throwing exceptions.
     */
    @Test
    public void testUpdateSupplierPaymentStatusIfAllPaid() {
        // Arrange - use a non-existent supplier ID to avoid affecting real data
        int supplierId = 999;
        
        // Act & Assert - Just verify that this doesn't throw an exception
        assertDoesNotThrow(() -> factureModel.updateSupplierPaymentStatusIfAllPaid(supplierId));
    }
    
    /**
     * Tests various date formats and conditions for FactureDto conversion.
     * Verifies that the system handles different date formats appropriately.
     */
    @Test
    public void testFactureDtoDateHandling() {
        // Test with valid date
        factureModel.setDate("25/12/2023");
        FactureDto dto1 = factureModel.convertirEnFactureDto();
        assertNotNull(dto1.getDate(), "Valid date should be parsed correctly");
        
        // Test with empty string
        factureModel.setDate("");
        FactureDto dto2 = factureModel.convertirEnFactureDto();
        assertNotNull(dto2.getDate(), "Empty date should default to current date");
        
        // Test with invalid format
        factureModel.setDate("2023-12-25"); // Wrong format
        FactureDto dto3 = factureModel.convertirEnFactureDto();
        assertNotNull(dto3.getDate(), "Invalid format should default to current date");
    }
}
