package esi.gestion.model.dto;

import java.util.Date;

public class FournisseurDto {

    private int id;
    private String fournisseur;
    private String address; 
    private Date date;
    private boolean estPayer;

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
}
