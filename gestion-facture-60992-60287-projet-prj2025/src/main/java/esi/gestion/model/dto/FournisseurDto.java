package esi.gestion.model.dto;

import java.util.Date;
import java.util.Objects;

/**
 * Data Transfer Object (DTO) for supplier information.
 * This class provides a structure for transferring supplier data between different layers of the application
 * without exposing the underlying implementation details of the domain objects.
 * It contains all necessary supplier data and provides methods to access and modify that data.
 * It also includes derived data such as the total unpaid amount across all invoices for this supplier.
 */
public class FournisseurDto {

    /** The unique identifier for the supplier */
    private int id;
    
    /** The name of the supplier */
    private String fournisseur;
    
    /** The address of the supplier */
    private String address; 
    
    /** The date when the supplier was added or last modified */
    private Date date;
    
    /** Flag indicating whether all invoices from this supplier have been paid */
    private boolean estPayer;
    
    /** The total amount of unpaid invoices for this supplier */
    private double totalUnpaidAmount;

    /**
     * Gets the supplier's unique identifier.
     * @return The supplier ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the supplier's unique identifier.
     * @param id The supplier ID to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the supplier's name.
     * @return The supplier name
     */
    public String getFournisseur() {
        return fournisseur;
    }

    /**
     * Sets the supplier's name.
     * @param fournisseur The supplier name to set
     */
    public void setFournisseur(String fournisseur) {
        this.fournisseur = fournisseur;
    }

    /**
     * Gets the supplier's address.
     * @return The supplier address
     */
    public String getAddress() {
        return address;
    }

    /**
     * Sets the supplier's address.
     * @param address The supplier address to set
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * Gets the date when the supplier was added or last modified.
     * @return The supplier date
     */
    public Date getDate() {
        return date;
    }

    /**
     * Sets the date when the supplier was added or last modified.
     * @param date The supplier date to set
     */
    public void setDate(Date date) {
        this.date = date;
    }

    /**
     * Checks if all invoices from this supplier have been paid.
     * @return true if all invoices are paid, false otherwise
     */
    public boolean isEstPayer() {
        return estPayer;
    }

    /**
     * Sets whether all invoices from this supplier have been paid.
     * @param estPayer true if all invoices are paid, false otherwise
     */
    public void setEstPayer(boolean estPayer) {
        this.estPayer = estPayer;
    }
    
    /**
     * Gets the total amount of unpaid invoices for this supplier.
     * This is a derived field that is calculated based on all invoices associated with this supplier.
     * @return The total unpaid amount
     */
    public double getTotalUnpaidAmount() {
        return totalUnpaidAmount;
    }
    
    /**
     * Sets the total amount of unpaid invoices for this supplier.
     * @param totalUnpaidAmount The total unpaid amount to set
     */
    public void setTotalUnpaidAmount(double totalUnpaidAmount) {
        this.totalUnpaidAmount = totalUnpaidAmount;
    }

    /**
     * Determines whether this supplier equals another object.
     * Two suppliers are considered equal if they have the same ID (if IDs are set),
     * or the same name (if IDs are not set).
     * 
     * @param o The object to compare with this supplier
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FournisseurDto that = (FournisseurDto) o;
        
        // Compare suppliers by ID (primary) or name (secondary)
        if (id != 0 && that.id != 0) {
            return id == that.id;
        } else {
            return Objects.equals(fournisseur, that.fournisseur);
        }
    }

    /**
     * Generates a hash code for this supplier based on its ID or name.
     * Uses ID for hash code if available, otherwise uses the company name.
     * 
     * @return A hash code value for this supplier
     */
    @Override
    public int hashCode() {
        // Use ID for hash code if available, otherwise use the company name
        return id != 0 ? Objects.hash(id) : Objects.hash(fournisseur);
    }
}
