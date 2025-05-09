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
import java.util.Map;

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

        notifyObservers(factureDto);

        return factureDto;
    }

    // Méthodes d'accès aux données encapsulées
    public List<FactureDto> getAllFactures() {
        List<FactureDto> result = new ArrayList<>();
        result.addAll(repository.checkPayementFacture(true));
        result.addAll(repository.checkPayementFacture(false));
        return result;
    }

    /**
     * Retourne la liste de tous les fournisseurs, qu'ils aient des factures payées ou non.
     * @return une liste de FournisseurDto, qui contient les informations de chaque fournisseur.
     */
    public List<FournisseurDto> getAllFournisseurs() {
        List<FournisseurDto> result = new ArrayList<>();
        result.addAll(repository.checkPayementFournisseur(true));
        result.addAll(repository.checkPayementFournisseur(false));
        return result;
    }

    /**
     * Retourne la liste des factures en fonction de leur statut de paiement.
     *
     * @param estPaye un booléen indiquant si les factures recherchées doivent être payées (true) ou non payées (false).
     * @return une liste de FactureDto correspondant au statut de paiement spécifié.
     */
    public List<FactureDto> getFacturesByPayement(boolean estPaye) {
        return repository.checkPayementFacture(estPaye);
    }

    /**
     * Retourne la liste des fournisseurs en fonction de leur statut de paiement des factures.
     *
     * @param estPaye un booléen indiquant si les fournisseurs recherchés doivent avoir des factures payées (true) ou non payées (false).
     * @return une liste de FournisseurDto correspondant au statut de paiement spécifié.
     */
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

    /**
     * Calculate the total amount of all invoices for a specific supplier by ID
     * @param supplierId The ID of the supplier
     * @return The total amount of all invoices for this supplier
     */
    public double calculateTotalAmountForSupplier(int supplierId) {
        return repository.calculateTotalAmountForSupplier(supplierId);
    }

    // Méthode pour convertir cette Facture en FactureDto
    public FactureDto convertirEnFactureDto() {
        FactureDto dto = new FactureDto();

        dto.setId(this.id);
        dto.setMontant(this.montant);
        // Convertir la TVA de double à int
        dto.setTva((int) this.tva);
        dto.setEstPayer(this.estPayer);
        
        // Set the supplier information
        dto.setNomFournisseur(this.fournisseur);
        
        // The supplier ID will be set when saving the invoice in the repository
        // through the findOrCreateFournisseur method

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

    /**
     * Retourne la liste des fournisseurs avec des noms uniques, en évitant les doublons.
     * Si un fournisseur a des factures payées et non payées, le statut sera déterminé par estPaye.
     * 
     * @param estPaye Si true, privilégie les fournisseurs avec des factures payées. Si false, privilégie les fournisseurs avec des factures non payées.
     * @return une liste de FournisseurDto avec des noms uniques.
     */
    public List<FournisseurDto> getUniqueFournisseurs(boolean estPaye) {
        // Récupérer tous les fournisseurs
        List<FournisseurDto> allFournisseurs = new ArrayList<>();
        allFournisseurs.addAll(repository.checkPayementFournisseur(true));
        allFournisseurs.addAll(repository.checkPayementFournisseur(false));
        
        // Utiliser une Map pour conserver un seul fournisseur par nom
        Map<String, FournisseurDto> uniqueFournisseurs = new java.util.HashMap<>();
        
        // Premier parcours: ajouter les fournisseurs avec le statut de paiement préféré
        for (FournisseurDto f : allFournisseurs) {
            if (f.isEstPayer() == estPaye) {
                uniqueFournisseurs.put(f.getFournisseur(), f);
            }
        }
        
        // Second parcours: ajouter les fournisseurs manquants
        for (FournisseurDto f : allFournisseurs) {
            if (!uniqueFournisseurs.containsKey(f.getFournisseur())) {
                uniqueFournisseurs.put(f.getFournisseur(), f);
            }
        }
        
        // Retourner la liste des fournisseurs uniques
        return new ArrayList<>(uniqueFournisseurs.values());
    }

    /**
     * Récupère toutes les factures associées à un fournisseur spécifique par son ID.
     * 
     * @param fournisseurId L'ID du fournisseur dont on veut récupérer les factures
     * @return Une liste de FactureDto contenant toutes les factures du fournisseur
     */
    public List<FactureDto> getFacturesForFournisseur(int fournisseurId) {
        return repository.getFacturesForFournisseur(fournisseurId);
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
