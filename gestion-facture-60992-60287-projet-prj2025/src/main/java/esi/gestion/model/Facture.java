package esi.gestion.model;

import esi.gestion.model.dto.FactureDto;
import esi.gestion.model.dto.FournisseurDto;
import esi.gestion.model.repository.DatabaseRepository;
import net.sourceforge.tess4j.TesseractException;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Facture {

    private int id;
    private String fournisseur;
    private double montant;
    private String date;
    private String adresseFournisseur;
    private String idFacture;
    private double tva;
    private boolean estPayer;

    private FactureScanner scanner;
    private DatabaseRepository repository;

    public Facture() {
        this.scanner = new FactureScanner();
        this.repository = new DatabaseRepository();
        this.estPayer = false; // Par défaut, la facture n'est pas payée
    }

    public void sauvegarder(FactureDto factureDto, FournisseurDto fournisseurDto) {
        repository.sauvegarder(factureDto);
        repository.sauvegarder(fournisseurDto);
    }


    public Facture importerFacture(String path) throws TesseractException, IOException {
        return scanner.scanFacture(path);
    }

    // Méthode pour convertir cette Facture en FactureDto
    public FactureDto convertirEnFactureDto() {
        FactureDto dto = new FactureDto();

        dto.setId(this.id);
        dto.setMontant(this.montant);
        // Convertir la TVA de double à int
        dto.setTva((int) this.tva);
        dto.setEstPayer(this.estPayer);

        // Convertir la date String en Date
        if (this.date != null && !this.date.isEmpty()) {
            try {
                // Format de date selon ce qui est extrait par l'OCR (par exemple, DD/MM/YYYY)
                SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
                Date dateObj = format.parse(this.date);
                dto.setDate(dateObj);
            } catch (ParseException e) {
                // En cas d'erreur, utiliser la date actuelle
                dto.setDate(new Date());
            }
        } else {
            dto.setDate(new Date());
        }

        return dto;
    }
    // Méthode pour convertir cette Facture en FactureDto
    public FournisseurDto convertirEnFournisseurDto() {
        FournisseurDto dto = new FournisseurDto();

        dto.setFournisseur(this.fournisseur);
        dto.setEstPayer(this.estPayer);

        // Convertir la date String en Date
        if (this.date != null && !this.date.isEmpty()) {
            try {
                // Format de date selon ce qui est extrait par l'OCR (par exemple, DD/MM/YYYY)
                SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
                Date dateObj = format.parse(this.date);
                dto.setDate(dateObj);
            } catch (ParseException e) {
                // En cas d'erreur, utiliser la date actuelle
                dto.setDate(new Date());
            }
        } else {
            dto.setDate(new Date());
        }

        return dto;
    }

    // Getters et Setters
    public String getFournisseur() {
        return fournisseur;
    }

    public void setFournisseur(String fournisseur) {
        this.fournisseur = fournisseur;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getAdresseFournisseur() {
        return adresseFournisseur;
    }

    public void setAdresseFournisseur(String adresseFournisseur) {
        this.adresseFournisseur = adresseFournisseur;
    }

    public String getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(String idFacture) {
        this.idFacture = idFacture;
    }

    public double getTva() {
        return tva;
    }

    public void setTva(double tva) {
        this.tva = tva;
    }

    public boolean isEstPayer() {
        return estPayer;
    }

    public void setEstPayer(boolean estPayer) {
        this.estPayer = estPayer;
    }

    @Override
    public String toString() {
        return "Facture #" + idFacture + "\n" +
                "Fournisseur: " + fournisseur + "\n" +
                "Adresse: " + adresseFournisseur + "\n" +
                "Date: " + date + "\n" +
                "Montant: " + montant + " €\n" +
                "TVA: " + tva + " €\n" +
                "Statut: " + (estPayer ? "Payée" : "Non payée");
    }
}