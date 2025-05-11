package esi.gestion.model.dto;

import java.util.Date;
import java.util.Objects;

/**
 * Data Transfer Object (DTO) for invoice information.
 * This class provides a structure for transferring invoice data between different layers of the application
 * without exposing the underlying implementation details of the domain objects.
 * It contains all necessary invoice data and provides methods to access and modify that data.
 */
public class FactureDto {
    /** The unique identifier for the invoice */
    private int id;
    
    /** The total amount of the invoice */
    private double montant;
    
    /** The date when the invoice was issued */
    private Date date;
    
    /** The VAT (Value Added Tax) percentage applied to the invoice */
    private int tva;
    
    /** Flag indicating whether the invoice has been paid */
    private boolean estPayer;
    
    /** The ID of the supplier who issued this invoice */
    private int fournisseurId; // ID reference to the supplier
    
    /** The name of the supplier for display purposes */
    private String nomFournisseur; // Name of the supplier for display purposes

    // Getters
    /**
     * Gets the invoice's unique identifier.
     * @return The invoice ID
     */
    public int getId() { return id; }
    
    /**
     * Checks if the invoice has been paid.
     * @return true if the invoice is paid, false otherwise
     */
    public boolean isEstPayer() { return estPayer; }
    
    /**
     * Gets the VAT percentage applied to this invoice.
     * @return The VAT percentage
     */
    public int getTva() { return tva; }
    
    /**
     * Gets the date when the invoice was issued.
     * @return The invoice date
     */
    public Date getDate() { return date; }
    
    /**
     * Gets the total amount of this invoice.
     * @return The invoice amount
     */
    public double getMontant() { return montant; }
    
    /**
     * Gets the ID of the supplier who issued this invoice.
     * @return The supplier ID
     */
    public int getFournisseurId() { return fournisseurId; }
    
    /**
     * Gets the name of the supplier who issued this invoice.
     * @return The supplier name
     */
    public String getNomFournisseur() { return nomFournisseur; }

    // Setters
    /**
     * Sets the invoice's unique identifier.
     * @param id The invoice ID to set
     */
    public void setId(int id) { this.id = id; }
    
    /**
     * Sets the total amount of this invoice.
     * @param montant The invoice amount to set
     */
    public void setMontant(double montant) { this.montant = montant; }
    
    /**
     * Sets the date when the invoice was issued.
     * @param date The invoice date to set
     */
    public void setDate(Date date) { this.date = date; }
    
    /**
     * Sets the VAT percentage applied to this invoice.
     * @param tva The VAT percentage to set
     */
    public void setTva(int tva) { this.tva = tva; }
    
    /**
     * Sets whether this invoice has been paid.
     * @param estPayer true if the invoice is paid, false otherwise
     */
    public void setEstPayer(boolean estPayer) { this.estPayer = estPayer; }
    
    /**
     * Sets the ID of the supplier who issued this invoice.
     * @param fournisseurId The supplier ID to set
     */
    public void setFournisseurId(int fournisseurId) { this.fournisseurId = fournisseurId; }
    
    /**
     * Sets the name of the supplier who issued this invoice.
     * @param nomFournisseur The supplier name to set
     */
    public void setNomFournisseur(String nomFournisseur) { this.nomFournisseur = nomFournisseur; }
    
    /**
     * Determines whether this invoice equals another object.
     * Two invoices are considered equal if they have the same ID.
     * 
     * @param o The object to compare with this invoice
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FactureDto that = (FactureDto) o;
        return id == that.id; // Compare only by ID for uniqueness
    }

    /**
     * Generates a hash code for this invoice based on its ID.
     * 
     * @return A hash code value for this invoice
     */
    @Override
    public int hashCode() {
        return Objects.hash(id); // More robust hash implementation
    }
}
