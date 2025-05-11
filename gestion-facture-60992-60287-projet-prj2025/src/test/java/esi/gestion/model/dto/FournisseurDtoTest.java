package esi.gestion.model.dto;

import org.junit.jupiter.api.Test;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the FournisseurDto class
 */
public class FournisseurDtoTest {

    @Test
    public void testFournisseurDtoGettersAndSetters() {
        // Arrange
        FournisseurDto fournisseurDto = new FournisseurDto();
        int id = 1;
        String fournisseur = "ABC Company";
        String address = "123 Main Street";
        Date date = new Date();
        boolean estPayer = true;
        double totalUnpaidAmount = 1500.75;

        // Act
        fournisseurDto.setId(id);
        fournisseurDto.setFournisseur(fournisseur);
        fournisseurDto.setAddress(address);
        fournisseurDto.setDate(date);
        fournisseurDto.setEstPayer(estPayer);
        fournisseurDto.setTotalUnpaidAmount(totalUnpaidAmount);

        // Assert
        assertEquals(id, fournisseurDto.getId());
        assertEquals(fournisseur, fournisseurDto.getFournisseur());
        assertEquals(address, fournisseurDto.getAddress());
        assertEquals(date, fournisseurDto.getDate());
        assertEquals(estPayer, fournisseurDto.isEstPayer());
        assertEquals(totalUnpaidAmount, fournisseurDto.getTotalUnpaidAmount());
    }

    @Test
    public void testEqualsWithId() {
        // Arrange
        FournisseurDto supplier1 = new FournisseurDto();
        supplier1.setId(1);
        supplier1.setFournisseur("Test Company");
        supplier1.setAddress("Address 1");

        FournisseurDto supplier2 = new FournisseurDto();
        supplier2.setId(1);
        supplier2.setFournisseur("Different Name"); // Different name
        supplier2.setAddress("Different Address"); // Different address

        FournisseurDto supplier3 = new FournisseurDto();
        supplier3.setId(2); // Different ID
        supplier3.setFournisseur("Test Company");
        supplier3.setAddress("Address 1");

        // Act & Assert
        assertEquals(supplier1, supplier2, "Suppliers with same ID should be equal regardless of other fields");
        assertNotEquals(supplier1, supplier3, "Suppliers with different IDs should not be equal");
    }

    @Test
    public void testEqualsWithoutId() {
        // Arrange
        FournisseurDto supplier1 = new FournisseurDto();
        supplier1.setId(0); // No ID
        supplier1.setFournisseur("Test Company");
        supplier1.setAddress("Address 1");

        FournisseurDto supplier2 = new FournisseurDto();
        supplier2.setId(0); // No ID
        supplier2.setFournisseur("Test Company");
        supplier2.setAddress("Different Address"); // Different address

        FournisseurDto supplier3 = new FournisseurDto();
        supplier3.setId(0); // No ID
        supplier3.setFournisseur("Different Company"); // Different name
        supplier3.setAddress("Address 1");

        // Act & Assert
        assertEquals(supplier1, supplier2, "Suppliers with same name should be equal when IDs are not set");
        assertNotEquals(supplier1, supplier3, "Suppliers with different names should not be equal when IDs are not set");
    }

    @Test
    public void testHashCodeWithId() {
        // Arrange
        FournisseurDto supplier1 = new FournisseurDto();
        supplier1.setId(1);
        supplier1.setFournisseur("Test Company");

        FournisseurDto supplier2 = new FournisseurDto();
        supplier2.setId(1);
        supplier2.setFournisseur("Different Name"); // Different name shouldn't affect hashCode

        FournisseurDto supplier3 = new FournisseurDto();
        supplier3.setId(2); // Different ID should produce different hashCode
        supplier3.setFournisseur("Test Company");

        // Act & Assert
        assertEquals(supplier1.hashCode(), supplier2.hashCode(), 
                "Objects with same ID should have same hashCode");
        assertNotEquals(supplier1.hashCode(), supplier3.hashCode(), 
                "Objects with different IDs should have different hashCode");
    }

    @Test
    public void testHashCodeWithoutId() {
        // Arrange
        FournisseurDto supplier1 = new FournisseurDto();
        supplier1.setId(0); // No ID
        supplier1.setFournisseur("Test Company");

        FournisseurDto supplier2 = new FournisseurDto();
        supplier2.setId(0); // No ID
        supplier2.setFournisseur("Test Company");

        FournisseurDto supplier3 = new FournisseurDto();
        supplier3.setId(0); // No ID
        supplier3.setFournisseur("Different Company"); // Different name should produce different hashCode

        // Act & Assert
        assertEquals(supplier1.hashCode(), supplier2.hashCode(), 
                "Objects with same name should have same hashCode when ID is not set");
        assertNotEquals(supplier1.hashCode(), supplier3.hashCode(), 
                "Objects with different names should have different hashCode when ID is not set");
    }
}
