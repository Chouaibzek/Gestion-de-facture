package esi.gestion.controller;

import esi.gestion.model.Facture;
import esi.gestion.model.dto.FactureDto;
import esi.gestion.model.dto.FournisseurDto;
import esi.gestion.model.thread.ThreadManager;
import esi.gestion.view.ViewController;
import net.sourceforge.tess4j.TesseractException;

import java.io.IOException;
import java.util.Date;
import java.util.List;

public class FactureController {
    private Facture factureModel;
    private ViewController view;
    private ThreadManager threadManager;

    public FactureController(Facture factureModel, ViewController view) {
        this.factureModel = factureModel;
        this.view = view;
        this.threadManager = new ThreadManager();
        this.factureModel.addObserver(view);
        this.threadManager.addObserver(view);
    }

    public FactureDto importerFacture(String path) throws TesseractException, IOException {
        return factureModel.importerFacture(path);
    }

    public void importerFacturesAsync(List<String> paths) {
        for (String path : paths) {
            threadManager.executerThread(() -> {
                try {
                    FactureDto factureDto = importerFacture(path);
                    threadManager.notifyObservers("IMPORT_SUCCESS:" + path);
                } catch (Exception e) {
                    threadManager.notifyObservers("IMPORT_ERROR:" + path + ":" + e.getMessage());
                }
            });
        }
    }

    public void sauvegarderFacture(FactureDto factureDto, FournisseurDto fournisseurDto) {
        factureModel.sauvegarder(factureDto, fournisseurDto);
    }

    public List<FactureDto> getAllFactures() {
        return factureModel.getAllFactures();
    }

    public List<FournisseurDto> getAllFournisseurs() {
        return factureModel.getAllFournisseurs();
    }

    public List<FactureDto> getFacturesByPayement(boolean estPaye) {
        return factureModel.getFacturesByPayement(estPaye);
    }

    public List<FournisseurDto> getFournisseursByPayement(boolean estPaye) {
        return factureModel.getFournisseursByPayement(estPaye);
    }

    public List<FournisseurDto> rechercherFournisseurs(String critere) {
        return factureModel.rechercherFournisseurs(critere);
    }

    public List<FournisseurDto> rechercherFournisseursByDate(Date date) {
        return factureModel.rechercherFournisseursByDate(date);
    }

    public FournisseurDto rechercherFournisseur(int id) {
        return factureModel.rechercherFournisseur(id);
    }

    public FactureDto rechercherFacture(int id) {
        return factureModel.rechercherFacture(id);
    }

    public List<FactureDto> rechercherFacturesParFournisseur(String fournisseur) {
        return factureModel.rechercherFacturesParFournisseur(fournisseur);
    }

    public double calculerMontantTotal(boolean estPaye) {
        return factureModel.calculerMontantTotal(estPaye);
    }

    public double calculerMontantFournisseur(String fournisseur, boolean estPaye) {
        return factureModel.calculerMontantFournisseur(fournisseur, estPaye);
    }

    /**
     * Récupère la liste des fournisseurs avec des noms uniques (sans doublons).
     * 
     * @param estPaye Si true, privilégie les fournisseurs avec des factures payées.
     *                Si false, privilégie les fournisseurs avec des factures non payées.
     * @return une liste de FournisseurDto avec des noms uniques
     */
    public List<FournisseurDto> getUniqueFournisseurs(boolean estPaye) {
        return factureModel.getUniqueFournisseurs(estPaye);
    }

    /**
     * Récupère toutes les factures associées à un fournisseur spécifique par son ID.
     * 
     * @param fournisseurId L'ID du fournisseur dont on veut récupérer les factures
     * @return Une liste de FactureDto contenant toutes les factures du fournisseur
     */
    public List<FactureDto> getFacturesForFournisseur(int fournisseurId) {
        return factureModel.getFacturesForFournisseur(fournisseurId);
    }

    /**
     * Calculate the total amount of all invoices for a specific supplier by ID
     * @param supplierId The ID of the supplier
     * @return The total amount of all invoices for this supplier
     */
    public double calculateTotalAmountForSupplier(int supplierId) {
        return factureModel.calculateTotalAmountForSupplier(supplierId);
    }

    public void arreterThreads() {
        threadManager.arreter();
    }
}
