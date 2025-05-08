package esi.gestion.model;

import esi.gestion.model.dto.FactureDto;
import esi.gestion.model.dto.FournisseurDto;
import esi.gestion.model.observer.Observable;
import esi.gestion.model.observer.Observer;
import esi.gestion.model.repository.DatabaseRepository;
import net.sourceforge.tess4j.TesseractException;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Facture implements Observable {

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

    private List<Observer> observers;

    public Facture() {
        this.scanner = new FactureScanner();
        this.repository = new DatabaseRepository();
        this.estPayer = false; // Par défaut, la facture n'est pas payée
        this.observers = new ArrayList<>();
    }

    @Override
    public void addObserver(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(Object data) {
        for (Observer observer : observers) {
            observer.update(this, data);
        }
    }

    public void sauvegarder(FactureDto factureDto, FournisseurDto fournisseurDto) {
        repository.sauvegarder(factureDto);
        repository.sauvegarder(fournisseurDto);
    }

    public FactureDto importerFacture(String path) throws TesseractException, IOException {
        Facture factureScannee = scanner.scanFacture(path);

        // Copier les données de la facture scannée dans cette instance
        this.fournisseur = factureScannee.getFournisseur();
        this.montant = factureScannee.getMontant();
        this.date = factureScannee.getDate();
        this.adresseFournisseur = factureScannee.getAdresseFournisseur();
        this.idFacture = factureScannee.getIdFacture();
        this.tva = factureScannee.getTva();
        this.estPayer = factureScannee.isEstPayer();

        // Convertir en DTO et sauvegarder
        FactureDto factureDto = convertirEnFactureDto();
        FournisseurDto fournisseurDto = convertirEnFournisseurDto();

        sauvegarder(factureDto, fournisseurDto);

<<<<<<< HEAD
=======
        notifyObservers(factureDto);

>>>>>>> Chouaib-60992
        return factureDto;
    }

    // Méthodes d'accès aux données encapsulées
    public List<FactureDto> getAllFactures() {
        List<FactureDto> result = new ArrayList<>();
        result.addAll(repository.checkPayementFacture(true));
        result.addAll(repository.checkPayementFacture(false));
        return result;
    }

    public List<FournisseurDto> getAllFournisseurs() {
        List<FournisseurDto> result = new ArrayList<>();
        result.addAll(repository.checkPayementFournisseur(true));
        result.addAll(repository.checkPayementFournisseur(false));
        return result;
    }

    public List<FactureDto> getFacturesByPayement(boolean estPaye) {
        return repository.checkPayementFacture(estPaye);
    }

    public List<FournisseurDto> getFournisseursByPayement(boolean estPaye) {
        return repository.checkPayementFournisseur(estPaye);
    }

    public List<FournisseurDto> rechercherFournisseurs(String critere) {
        return repository.rechercher(critere);
    }

    public List<FournisseurDto> rechercherFournisseursByDate(Date date) {
        return repository.rechercher(date);
    }

    public FournisseurDto rechercherFournisseur(int id) {
        return repository.rechercher(id);
    }

    public FactureDto rechercherFacture(int id) {
        return repository.rechercherFacture(id);
    }

    public List<FactureDto> rechercherFacturesParFournisseur(String fournisseur) {
        // Pour l'instant, retourner toutes les factures
        return getAllFactures();
    }

    public double calculerMontantTotal(boolean estPaye) {
        return repository.calculeMontantTotal(estPaye);
    }

    public double calculerMontantFournisseur(String fournisseur, boolean estPaye) {
        try {
            // Utiliser une version simplifiée qui évite l'erreur SQL
            return repository.calculeMontantTotal(estPaye);
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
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

    // Méthode pour convertir cette Facture en FournisseurDto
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
}
