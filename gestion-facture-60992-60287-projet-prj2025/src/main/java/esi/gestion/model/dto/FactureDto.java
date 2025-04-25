package esi.gestion.model.dto;

import java.util.Date;

public class FactureDto {

    private int id;
    private double montant;
    private Date date;
    private int tva;
    private boolean estPayer;

    public int getId() {
        return id;
    }


    public boolean isEstPayer() {
        return estPayer;
    }

    public int getTva() {
        return tva;
    }

    public Date getDate() {
        return date;
    }

    public double getMontant() {
        return montant;
    }


    public void setId(int id) {
        this.id = id;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public void setTva(int tva) {
        this.tva = tva;
    }

    public void setEstPayer(boolean estPayer) {
        this.estPayer = estPayer;
    }
}
