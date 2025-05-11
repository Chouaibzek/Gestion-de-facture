package esi.gestion.model.dto;

import org.junit.jupiter.api.Test;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the FactureDto class
 */
public class FactureDtoTest {

    @Test
    public void testFactureDtoGettersAndSetters() {
        // Arrange
        FactureDto factureDto = new FactureDto();
        int id = 1;
        double montant = 150.50;
        Date date = new Date();
        int tva = 21;
        boolean estPayer = false;
        int fournisseurId = 5;
        String nomFournisseur = "ABC Supplies";

        // Act
        factureDto.setId(id);
        factureDto.setMontant(montant);
        factureDto.setDate(date);
        factureDto.setTva(tva);
        factureDto.setEstPayer(estPayer);
        factureDto.setFournisseurId(fournisseurId);
        factureDto.setNomFournisseur(nomFournisseur);

        // Assert
        assertEquals(id, factureDto.getId());
        assertEquals(montant, factureDto.getMontant());
        assertEquals(date, factureDto.getDate());
        assertEquals(tva, factureDto.getTva());
        assertEquals(estPayer, factureDto.isEstPayer());
        assertEquals(fournisseurId, factureDto.getFournisseurId());
        assertEquals(nomFournisseur, factureDto.getNomFournisseur());
    }

    @Test
    public void testFactureDtoEquals() {
        // Arrange
        FactureDto factureDto1 = new FactureDto();
        factureDto1.setId(1);
        factureDto1.setMontant(100.0);
        factureDto1.setNomFournisseur("Test Supplier");

        FactureDto factureDto2 = new FactureDto();
        factureDto2.setId(1);
        factureDto2.setMontant(200.0); // Different amount
        factureDto2.setNomFournisseur("Different Name"); // Different name

        FactureDto factureDto3 = new FactureDto();
        factureDto3.setId(2); // Different ID
        factureDto3.setMontant(100.0);
        factureDto3.setNomFournisseur("Test Supplier");

        // Act & Assert
        assertEquals(factureDto1, factureDto2, "Invoices with same ID should be equal regardless of other fields");
        assertNotEquals(factureDto1, factureDto3, "Invoices with different IDs should not be equal");
        assertNotEquals(factureDto1, null, "Invoice should not be equal to null");
        assertNotEquals(factureDto1, "String object", "Invoice should not be equal to object of different class");
        assertEquals(factureDto1, factureDto1, "Invoice should be equal to itself");
    }

    @Test
    public void testFactureDtoHashCode() {
        // Arrange
        FactureDto factureDto1 = new FactureDto();
        factureDto1.setId(1);
        factureDto1.setMontant(100.0);

        FactureDto factureDto2 = new FactureDto();
        factureDto2.setId(1);
        factureDto2.setMontant(200.0); // Different amount shouldn't affect hashCode

        FactureDto factureDto3 = new FactureDto();
        factureDto3.setId(2); // Different ID should produce different hashCode
        factureDto3.setMontant(100.0);

        // Act & Assert
        assertEquals(factureDto1.hashCode(), factureDto2.hashCode(), 
                "Objects with same ID should have same hashCode");
        assertNotEquals(factureDto1.hashCode(), factureDto3.hashCode(), 
                "Objects with different IDs should have different hashCode");
    }
}
