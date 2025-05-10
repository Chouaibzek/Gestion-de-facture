package esi.gestion.model.dto;

import java.util.Date;
import java.util.Objects;

public class FactureDto {
    private int id;
    private double montant;
    private Date date;
    private int tva;
    private boolean estPayer;
    private int fournisseurId; // ID reference to the supplier
    private String nomFournisseur; // Name of the supplier for display purposes

    // Getters
    public int getId() { return id; }
    public boolean isEstPayer() { return estPayer; }
    public int getTva() { return tva; }
    public Date getDate() { return date; }
    public double getMontant() { return montant; }
    public int getFournisseurId() { return fournisseurId; }
    public String getNomFournisseur() { return nomFournisseur; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setMontant(double montant) { this.montant = montant; }
    public void setDate(Date date) { this.date = date; }
    public void setTva(int tva) { this.tva = tva; }
    public void setEstPayer(boolean estPayer) { this.estPayer = estPayer; }
    public void setFournisseurId(int fournisseurId) { this.fournisseurId = fournisseurId; }
    public void setNomFournisseur(String nomFournisseur) { this.nomFournisseur = nomFournisseur; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FactureDto that = (FactureDto) o;
        return id == that.id; // Compare only by ID for uniqueness
    }

    @Override
    public int hashCode() {
        return Objects.hash(id); // More robust hash implementation
    }
}
