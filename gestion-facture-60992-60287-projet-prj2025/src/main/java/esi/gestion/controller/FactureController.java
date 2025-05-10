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
     * @param estPaye Si true, privilégie les fournisseurs avec des factures payées.
     * Si false, privilégie les fournisseurs avec des factures non payées.
     * @return une liste de FournisseurDto avec des noms uniques
     */
    public List<FournisseurDto> getUniqueFournisseurs(boolean estPaye) {
        return factureModel.getUniqueFournisseurs(estPaye);
    }

    /**
     * Updates the payment status of an invoice in the database
     * @param invoice The invoice with the updated payment status
     */
    public void updatePaymentStatus(FactureDto invoice) {
        factureModel.updatePaymentStatus(invoice);
    }

    /**
     * Gets all invoices for a specific supplier
     * @param fournisseurId The supplier ID
     * @return List of invoices for the supplier
     */
    public List<FactureDto> getFacturesForFournisseur(int fournisseurId) {
        return factureModel.getFacturesForFournisseur(fournisseurId);
    }

    /**
     * Calculates the total amount for all invoices of a supplier
     * @param fournisseurId The supplier ID
     * @return The total amount
     */
    public double calculateTotalAmountForSupplier(int fournisseurId) {
        return factureModel.calculateTotalAmountForSupplier(fournisseurId);
    }

    public void arreterThreads() {
        threadManager.arreter();
    }
}
