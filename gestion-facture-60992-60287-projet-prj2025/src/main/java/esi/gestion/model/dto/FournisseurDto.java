package esi.gestion.model.dto;

import java.util.Date;
import java.util.Objects;

public class FournisseurDto {

    private int id;
    private String fournisseur;
    private String address; 
    private Date date;
    private boolean estPayer;
    private double totalUnpaidAmount;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFournisseur() {
        return fournisseur;
    }

    public void setFournisseur(String fournisseur) {
        this.fournisseur = fournisseur;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public boolean isEstPayer() {
        return estPayer;
    }

    public void setEstPayer(boolean estPayer) {
        this.estPayer = estPayer;
    }
    
    public double getTotalUnpaidAmount() {
        return totalUnpaidAmount;
    }
    
    public void setTotalUnpaidAmount(double totalUnpaidAmount) {
        this.totalUnpaidAmount = totalUnpaidAmount;
    }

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

    @Override
    public int hashCode() {
        // Use ID for hash code if available, otherwise use the company name
        return id != 0 ? Objects.hash(id) : Objects.hash(fournisseur);
    }
}
