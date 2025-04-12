package esi.gestion.model.dto;

import java.util.Date;

public class FournisseurDto {

    private int id;
    private String fournisseur;
    private Date date;
    private boolean estPayer;


    public void setId(int id) {
        this.id = id;
    }

    public void setFournisseur(String fournisseur) {
        this.fournisseur = fournisseur;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public void setEstPayer(boolean estPayer) {
        this.estPayer = estPayer;
    }
}
