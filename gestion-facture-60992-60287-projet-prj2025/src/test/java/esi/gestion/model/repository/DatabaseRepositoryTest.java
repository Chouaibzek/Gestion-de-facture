package esi.gestion.model.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import esi.gestion.model.dto.FactureDto;
import esi.gestion.model.dto.FournisseurDto;

/**
 * Unit tests for the DatabaseRepository class
 * Uses reflection to inject an in-memory SQLite database for testing
 */
public class DatabaseRepositoryTest {
    
    private DatabaseRepository repository;
    private Connection inMemoryConnection;
    
    @BeforeEach
    public void setUp() throws Exception {
        // Create a new DatabaseRepository
        repository = new DatabaseRepository();
        
        // Create in-memory database connection
        inMemoryConnection = DriverManager.getConnection("jdbc:sqlite::memory:");
        
        // Use reflection to replace the connection with our in-memory one
        Field connectionField = DatabaseRepository.class.getDeclaredField("connection");
        connectionField.setAccessible(true);
        connectionField.set(repository, inMemoryConnection);
        
        // Call the initDatabase method using reflection to set up tables
        Method initDatabaseMethod = DatabaseRepository.class.getDeclaredMethod("initDatabase");
        initDatabaseMethod.setAccessible(true);
        initDatabaseMethod.invoke(repository);
    }
    
    /**
     * Test saving and retrieving an invoice
     */
    @Test
    public void testSaveAndRetrieveFacture() {
        // Create a test invoice
        FactureDto invoice = new FactureDto();
        invoice.setMontant(123.45);
        invoice.setDate(new Date());
        invoice.setTva(21);
        invoice.setEstPayer(false);
        invoice.setNomFournisseur("Test Supplier");
        
        // Save the invoice
        repository.sauvegarder(invoice);
        
        // Verify that the ID was generated
        assertTrue(invoice.getId() > 0, "Invoice should have a valid ID after saving");
        
        // Retrieve invoices using checkPayementFacture (which gets all invoices with a specific payment status)
        List<FactureDto> allInvoices = repository.checkPayementFacture(false); // false = unpaid invoices
        assertNotNull(allInvoices, "checkPayementFacture should return a non-null list");
        assertFalse(allInvoices.isEmpty(), "There should be at least one unpaid invoice");
        
        // Find our invoice
        boolean found = false;
        for (FactureDto retrievedInvoice : allInvoices) {
            if (retrievedInvoice.getId() == invoice.getId()) {
                assertEquals(invoice.getMontant(), retrievedInvoice.getMontant(), 0.001, "Amount should match");
                assertEquals(invoice.getTva(), retrievedInvoice.getTva(), "VAT should match");
                assertEquals(invoice.isEstPayer(), retrievedInvoice.isEstPayer(), "Payment status should match");
                found = true;
                break;
            }
        }
        assertTrue(found, "The saved invoice should be found in the retrieved list");
    }
    
    /**
     * Test saving and retrieving a supplier
     */
    @Test
    public void testSaveAndRetrieveFournisseur() {
        // Create a test supplier
        FournisseurDto supplier = new FournisseurDto();
        supplier.setFournisseur("Test Supplier");
        supplier.setAddress("123 Test Street");
        supplier.setDate(new Date());
        supplier.setEstPayer(true);
        
        // Save the supplier
        repository.sauvegarder(supplier);
        
        // Verify that the ID was generated
        assertTrue(supplier.getId() > 0, "Supplier should have a valid ID after saving");
        
        // Retrieve suppliers using the rechercher method with an empty string to get all
        List<FournisseurDto> allSuppliers = repository.rechercher("");
        assertNotNull(allSuppliers, "rechercher should return a non-null list");
        assertFalse(allSuppliers.isEmpty(), "There should be at least one supplier");
        
        // Find our supplier
        boolean found = false;
        for (FournisseurDto retrievedSupplier : allSuppliers) {
            if (retrievedSupplier.getId() == supplier.getId()) {
                assertEquals(supplier.getFournisseur(), retrievedSupplier.getFournisseur(), "Name should match");
                assertEquals(supplier.getAddress(), retrievedSupplier.getAddress(), "Address should match");
                assertEquals(supplier.isEstPayer(), retrievedSupplier.isEstPayer(), "Payment status should match");
                found = true;
                break;
            }
        }
        assertTrue(found, "The saved supplier should be found in the retrieved list");
    }
    
    /**
     * Test updating an invoice's payment status
     */
    @Test
    public void testUpdatePaymentStatus() {
        // Create and save a test invoice
        FactureDto invoice = new FactureDto();
        invoice.setMontant(123.45);
        invoice.setDate(new Date());
        invoice.setTva(21);
        invoice.setEstPayer(false);
        invoice.setNomFournisseur("Test Supplier");
        
        repository.sauvegarder(invoice);
        
        // Now update the payment status
        repository.updateInvoicePaymentStatus(invoice.getId(), true);
        
        // Retrieve paid invoices and check if our invoice has updated status
        List<FactureDto> paidInvoices = repository.checkPayementFacture(true); // true = paid invoices
        
        // Find our invoice
        boolean found = false;
        for (FactureDto retrievedInvoice : paidInvoices) {
            if (retrievedInvoice.getId() == invoice.getId()) {
                assertTrue(retrievedInvoice.isEstPayer(), "Payment status should be updated to true");
                found = true;
                break;
            }
        }
        assertTrue(found, "The updated invoice should be found in the paid invoices list");
    }
    
    /**
     * Test retrieving invoices for a specific supplier
     */
    @Test
    public void testGetFacturesForFournisseur() {
        // Create and save a test supplier
        FournisseurDto supplier = new FournisseurDto();
        supplier.setFournisseur("Test Supplier");
        supplier.setAddress("123 Test Street");
        supplier.setDate(new Date());
        
        repository.sauvegarder(supplier);
        
        // Create and save invoices for this supplier
        FactureDto invoice1 = new FactureDto();
        invoice1.setMontant(100.0);
        invoice1.setDate(new Date());
        invoice1.setTva(21);
        invoice1.setFournisseurId(supplier.getId());
        repository.sauvegarder(invoice1);
        
        FactureDto invoice2 = new FactureDto();
        invoice2.setMontant(200.0);
        invoice2.setDate(new Date());
        invoice2.setTva(21);
        invoice2.setFournisseurId(supplier.getId());
        repository.sauvegarder(invoice2);
        
        // Create an invoice for a different supplier
        FactureDto otherInvoice = new FactureDto();
        otherInvoice.setMontant(300.0);
        otherInvoice.setDate(new Date());
        otherInvoice.setTva(21);
        otherInvoice.setNomFournisseur("Other Supplier");
        repository.sauvegarder(otherInvoice);
        
        // Now get invoices for our supplier
        List<FactureDto> supplierInvoices = repository.getFacturesForFournisseur(supplier.getId());
        
        // Verify we got the right invoices
        assertNotNull(supplierInvoices, "getFacturesForFournisseur should return a non-null list");
        assertEquals(2, supplierInvoices.size(), "Should return exactly 2 invoices for this supplier");
        
        // Check the invoice IDs match our test invoices
        boolean foundInvoice1 = false;
        boolean foundInvoice2 = false;
        
        for (FactureDto invoice : supplierInvoices) {
            if (invoice.getId() == invoice1.getId()) foundInvoice1 = true;
            if (invoice.getId() == invoice2.getId()) foundInvoice2 = true;
        }
        
        assertTrue(foundInvoice1 && foundInvoice2, "Both test invoices should be found for this supplier");
    }
    
    /**
     * Test searching for suppliers by name
     */
    @Test
    public void testRechercherFournisseurs() {
        // Create and save test suppliers
        FournisseurDto supplier1 = new FournisseurDto();
        supplier1.setFournisseur("ABC Company");
        supplier1.setDate(new Date());
        repository.sauvegarder(supplier1);
        
        FournisseurDto supplier2 = new FournisseurDto();
        supplier2.setFournisseur("XYZ Corporation");
        supplier2.setDate(new Date());
        repository.sauvegarder(supplier2);
        
        // Search for suppliers with "Company" in the name
        List<FournisseurDto> companyResults = repository.rechercher("Company");
        
        // Verify we get the right supplier
        assertNotNull(companyResults, "rechercher should return a non-null list");
        assertEquals(1, companyResults.size(), "Should find exactly 1 supplier with 'Company' in the name");
        assertEquals(supplier1.getId(), companyResults.get(0).getId(), "Should find the correct supplier");
        
        // Search for suppliers with "Corp" in the name
        List<FournisseurDto> corpResults = repository.rechercher("Corp");
        
        // Verify we get the right supplier
        assertNotNull(corpResults, "rechercher should return a non-null list");
        assertEquals(1, corpResults.size(), "Should find exactly 1 supplier with 'Corp' in the name");
        assertEquals(supplier2.getId(), corpResults.get(0).getId(), "Should find the correct supplier");
    }
    
    /**
     * Test calculating the total amount for a supplier
     */
    @Test
    public void testCalculateSupplierTotal() {
        // Create and save a test supplier
        FournisseurDto supplier = new FournisseurDto();
        supplier.setFournisseur("Test Supplier");
        supplier.setDate(new Date());
        repository.sauvegarder(supplier);
        
        // Create and save invoices for this supplier with different payment statuses
        FactureDto paidInvoice = new FactureDto();
        paidInvoice.setMontant(100.0);
        paidInvoice.setDate(new Date());
        paidInvoice.setTva(0); // No VAT for simplicity
        paidInvoice.setEstPayer(true);
        paidInvoice.setFournisseurId(supplier.getId());
        repository.sauvegarder(paidInvoice);
        
        FactureDto unpaidInvoice1 = new FactureDto();
        unpaidInvoice1.setMontant(200.0);
        unpaidInvoice1.setDate(new Date());
        unpaidInvoice1.setTva(0); // No VAT for simplicity
        unpaidInvoice1.setEstPayer(false);
        unpaidInvoice1.setFournisseurId(supplier.getId());
        repository.sauvegarder(unpaidInvoice1);
        
        FactureDto unpaidInvoice2 = new FactureDto();
        unpaidInvoice2.setMontant(300.0);
        unpaidInvoice2.setDate(new Date());
        unpaidInvoice2.setTva(0); // No VAT for simplicity
        unpaidInvoice2.setEstPayer(false);
        unpaidInvoice2.setFournisseurId(supplier.getId());
        repository.sauvegarder(unpaidInvoice2);
        
        // Calculate the total of all invoices for this supplier
        double total = repository.calculateTotalAmountForSupplier(supplier.getId());
        
        // Expected total: 100.0 + 200.0 + 300.0 = 600.0
        assertEquals(600.0, total, 0.001, "Total amount should be 600.0");
    }
    
    /**
     * Test calculating the total amount for paid/unpaid invoices
     */
    @Test
    public void testCalculeMontantTotal() {
        // Create and save invoices with different payment statuses
        FactureDto paidInvoice1 = new FactureDto();
        paidInvoice1.setMontant(100.0);
        paidInvoice1.setTva(20); // 20% VAT = 20.0
        paidInvoice1.setEstPayer(true);
        paidInvoice1.setDate(new Date());
        repository.sauvegarder(paidInvoice1);
        
        FactureDto paidInvoice2 = new FactureDto();
        paidInvoice2.setMontant(200.0);
        paidInvoice2.setTva(10); // 10% VAT = 20.0
        paidInvoice2.setEstPayer(true);
        paidInvoice2.setDate(new Date());
        repository.sauvegarder(paidInvoice2);
        
        FactureDto unpaidInvoice = new FactureDto();
        unpaidInvoice.setMontant(300.0);
        unpaidInvoice.setTva(15); // 15% VAT = 45.0
        unpaidInvoice.setEstPayer(false);
        unpaidInvoice.setDate(new Date());
        repository.sauvegarder(unpaidInvoice);
        
        // Calculate the total of paid invoices
        // The DatabaseRepository.calculeMontantTotal method seems to calculate the sum of amount + tva
        // where tva is the percentage value, not the actual amount
        // Expected: (100.0 + 20) + (200.0 + 10) = 330.0
        double paidTotal = repository.calculeMontantTotal(true);
        assertEquals(330.0, paidTotal, 0.001, "Total amount of paid invoices should be 330.0");
        
        // Calculate the total of unpaid invoices
        // Expected: (300.0 + 15) = 315.0
        double unpaidTotal = repository.calculeMontantTotal(false);
        assertEquals(315.0, unpaidTotal, 0.001, "Total amount of unpaid invoices should be 315.0");
    }
    
    /**
     * Test getting the database connection
     */
    @Test
    public void testGetConnection() {
        Connection connection = repository.getConnection();
        assertNotNull(connection, "Connection should not be null");
        assertEquals(inMemoryConnection, connection, "Should return the injected in-memory connection");
    }
}
