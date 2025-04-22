package esi.gestion.model.dto;

import java.util.Date;

public class FournisseurDto {

    private String fournisseur;
    private Date date;
    private boolean estPayer;

    public void setFournisseur(String fournisseur) {
        this.fournisseur = fournisseur;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public void setEstPayer(boolean estPayer) {
        this.estPayer = estPayer;
    }

    public String getFournisseur() {
        return fournisseur;
    }

    public Date getDate() {
        return date;
    }

    public boolean isEstPayer() {
        return estPayer;
    }
}
