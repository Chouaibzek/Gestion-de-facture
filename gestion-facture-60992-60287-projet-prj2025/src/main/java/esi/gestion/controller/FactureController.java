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

/**
 * Controller class that manages the interaction between the invoice model and the view.
 * Handles operations such as importing invoices, saving data, and retrieving information from the model.
 */
public class FactureController {
    private Facture factureModel;
    private ViewController view;
    private ThreadManager threadManager;

    /**
     * Constructor for the FactureController.
     * Initializes the model, view, and thread manager, and sets up the observer relationships.
     * 
     * @param factureModel The invoice model
     * @param view The view controller
     */
    public FactureController(Facture factureModel, ViewController view) {
        this.factureModel = factureModel;
        this.view = view;
        this.threadManager = new ThreadManager();
        this.factureModel.addObserver(view);
        this.threadManager.addObserver(view);
    }

    /**
     * Imports an invoice from a PDF file.
     * 
     * @param path The path to the PDF file
     * @return The imported invoice as a FactureDto
     * @throws TesseractException If there is an error during OCR processing
     * @throws IOException If there is an error reading the file
     */
    public FactureDto importerFacture(String path) throws TesseractException, IOException {
        return factureModel.importerFacture(path);
    }

    /**
     * Asynchronously imports multiple invoices from PDF files.
     * Uses a thread manager to process each file in a separate thread.
     * 
     * @param paths A list of paths to PDF files
     */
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

    /**
     * Saves an invoice and its associated supplier to the database.
     * 
     * @param factureDto The invoice data to save
     * @param fournisseurDto The supplier data to save
     */
    public void sauvegarderFacture(FactureDto factureDto, FournisseurDto fournisseurDto) {
        factureModel.sauvegarder(factureDto, fournisseurDto);
    }

    /**
     * Retrieves all invoices from the database.
     * 
     * @return A list of all invoices
     */
    public List<FactureDto> getAllFactures() {
        return factureModel.getAllFactures();
    }

    /**
     * Retrieves all suppliers from the database.
     * 
     * @return A list of all suppliers
     */
    public List<FournisseurDto> getAllFournisseurs() {
        return factureModel.getAllFournisseurs();
    }

    /**
     * Retrieves invoices filtered by payment status.
     * 
     * @param estPaye True to get paid invoices, false to get unpaid invoices
     * @return A list of invoices matching the payment status
     */
    public List<FactureDto> getFacturesByPayement(boolean estPaye) {
        return factureModel.getFacturesByPayement(estPaye);
    }

    /**
     * Searches for suppliers by name criteria.
     * 
     * @param critere The search criteria (supplier name)
     * @return A list of suppliers matching the search criteria
     */
    public List<FournisseurDto> rechercherFournisseurs(String critere) {
        return factureModel.rechercherFournisseurs(critere);
    }

    /**
     * Searches for suppliers by date.
     * 
     * @param date The date to search for
     * @return A list of suppliers with the specified date
     */
    public List<FournisseurDto> rechercherFournisseursByDate(Date date) {
        return factureModel.rechercherFournisseursByDate(date);
    }

    /**
     * Calculates the total amount of all invoices with the specified payment status.
     * 
     * @param estPaye True to calculate total for paid invoices, false for unpaid invoices
     * @return The total amount
     */
    public double calculerMontantTotal(boolean estPaye) {
        return factureModel.calculerMontantTotal(estPaye);
    }

    /**
     * Calculates the total amount of invoices for a specific supplier with the specified payment status.
     * 
     * @param fournisseur The name of the supplier
     * @param estPaye True to calculate total for paid invoices, false for unpaid invoices
     * @return The total amount for the supplier
     */
    public double calculerMontantFournisseur(String fournisseur, boolean estPaye) {
        return factureModel.calculerMontantFournisseur(fournisseur, estPaye);
    }

    /**
     * Retrieves a list of unique suppliers, prioritizing those with the specified payment status.
     * 
     * @param estPaye If true, prioritizes suppliers with paid invoices; if false, prioritizes suppliers with unpaid invoices
     * @return A list of unique suppliers
     */
    public List<FournisseurDto> getUniqueFournisseurs(boolean estPaye) {
        return factureModel.getUniqueFournisseurs(estPaye);
    }

    /**
     * Updates the payment status of an invoice in the database.
     * 
     * @param invoice The invoice with the updated payment status
     */
    public void updatePaymentStatus(FactureDto invoice) {
        factureModel.updatePaymentStatus(invoice);
    }

    /**
     * Retrieves all invoices for a specific supplier.
     * 
     * @param fournisseurId The supplier ID
     * @return A list of invoices for the specified supplier
     */
    public List<FactureDto> getFacturesForFournisseur(int fournisseurId) {
        return factureModel.getFacturesForFournisseur(fournisseurId);
    }

    /**
     * Calculates the total amount for all invoices of a supplier.
     * 
     * @param fournisseurId The supplier ID
     * @return The total amount for the supplier
     */
    public double calculateTotalAmountForSupplier(int fournisseurId) {
        return factureModel.calculateTotalAmountForSupplier(fournisseurId);
    }

    /**
     * Stops all running threads managed by the thread manager.
     * Should be called when the application is closing to ensure proper cleanup.
     */
    public void arreterThreads() {
        threadManager.arreter();
    }
}
