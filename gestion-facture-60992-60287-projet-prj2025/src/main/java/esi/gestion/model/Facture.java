package esi.gestion.model;

import esi.gestion.model.dto.FactureDto;
import esi.gestion.model.dto.FournisseurDto;
import esi.gestion.model.observer.Observable;
import esi.gestion.model.observer.Observer;
import esi.gestion.model.repository.DatabaseRepository;
import net.sourceforge.tess4j.TesseractException;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Represents an invoice in the system.
 * This class manages invoice data, database operations, and implements the Observable pattern
 * to notify observers of changes to invoice data.
 */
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

    /**
     * Constructor that initializes a new invoice.
     * Sets up the scanner, database repository, and observer list.
     * By default, the invoice is marked as unpaid.
     */
    public Facture() {
        this.scanner = new FactureScanner();
        this.repository = new DatabaseRepository();
        this.estPayer = false; 
        this.observers = new ArrayList<>();
    }

    /**
     * Adds an observer to the list of observers.
     * Observers will be notified of changes to this invoice.
     * 
     * @param observer The observer to add
     */
    @Override
    public void addObserver(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Removes an observer from the list of observers.
     * 
     * @param observer The observer to remove
     */
    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    /**
     * Notifies all observers of a change to this invoice.
     * 
     * @param data The data to pass to the observers
     */
    @Override
    public void notifyObservers(Object data) {
        for (Observer observer : observers) {
            observer.update(this, data);
        }
    }

    /**
     * Saves an invoice and its associated supplier to the database.
     * 
     * @param factureDto The invoice data transfer object to save
     * @param fournisseurDto The supplier data transfer object to save
     */
    public void sauvegarder(FactureDto factureDto, FournisseurDto fournisseurDto) {
        repository.sauvegarder(factureDto);
        repository.sauvegarder(fournisseurDto);
    }

    /**
     * Imports an invoice from a PDF file.
     * Scans the PDF, extracts invoice information, saves it to the database,
     * and notifies observers of the new invoice.
     * 
     * @param path The path to the PDF file
     * @return A FactureDto object containing the imported invoice data
     * @throws TesseractException If there is an error during OCR processing
     * @throws IOException If there is an error reading the PDF file
     */
    public FactureDto importerFacture(String path) throws TesseractException, IOException {
        Facture factureScannee = scanner.scanFacture(path);
        this.fournisseur = factureScannee.getFournisseur();
        this.montant = factureScannee.getMontant();
        this.date = factureScannee.getDate();
        this.adresseFournisseur = factureScannee.getAdresseFournisseur();
        this.idFacture = factureScannee.getIdFacture();
        this.tva = factureScannee.getTva();
        this.estPayer = factureScannee.isEstPayer();
        FactureDto factureDto = convertirEnFactureDto();
        FournisseurDto fournisseurDto = convertirEnFournisseurDto();
        sauvegarder(factureDto, fournisseurDto);
        notifyObservers(factureDto);
        return factureDto;
    }

    /**
     * Retrieves all invoices from the database.
     * 
     * @return A list of all invoices as FactureDto objects
     */
    public List<FactureDto> getAllFactures() {
        String sql = "SELECT f.*, s.fournisseur as nomFournisseur FROM factures f " +
                "LEFT JOIN fournisseurs s ON f.fournisseurId = s.id";
        List<FactureDto> result = new ArrayList<>();

        try (Statement stmt = repository.getConnection().createStatement();
             java.sql.ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                FactureDto facture = createFactureDtoFromResultSet(rs);
                result.add(facture);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return result;
    }

    /**
     * Creates a FactureDto object from a database result set.
     * 
     * @param rs The result set containing invoice data
     * @return A FactureDto object populated with data from the result set
     * @throws SQLException If there is an error accessing the result set
     */
    private FactureDto createFactureDtoFromResultSet(java.sql.ResultSet rs) throws SQLException {
        FactureDto facture = new FactureDto();
        facture.setId(rs.getInt("id"));
        facture.setMontant(rs.getDouble("montant"));

        String dateStr = rs.getString("date");
        parseAndSetDate(facture, dateStr);

        facture.setTva(rs.getInt("tva"));
        facture.setEstPayer(rs.getBoolean("estPayer"));
        facture.setFournisseurId(rs.getInt("fournisseurId"));

        String nomFournisseur = rs.getString("nomFournisseur");
        if (nomFournisseur != null) {
            facture.setNomFournisseur(nomFournisseur);
        }

        return facture;
    }

    /**
     * Parses a date string and sets it on a FactureDto object.
     * If the date string is invalid or empty, sets the current date.
     * 
     * @param dto The FactureDto object to update
     * @param dateStr The date string to parse (expected format: yyyy-MM-dd)
     */
    private void parseAndSetDate(FactureDto dto, String dateStr) {
        if (dateStr != null && !dateStr.isEmpty()) {
            try {
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                Date date = format.parse(dateStr);
                dto.setDate(date);
            } catch (Exception e) {
                dto.setDate(new Date());
            }
        } else {
            dto.setDate(new Date());
        }
    }

    /**
     * Retrieves all suppliers from the database.
     * 
     * @return A list of all suppliers as FournisseurDto objects
     */
    public List<FournisseurDto> getAllFournisseurs() {
        List<FournisseurDto> result = new ArrayList<>();
        String sql = "SELECT * FROM fournisseurs";
        try (Statement stmt = repository.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                FournisseurDto fournisseur = new FournisseurDto();
                fournisseur.setId(rs.getInt("id"));
                fournisseur.setFournisseur(rs.getString("fournisseur"));
                fournisseur.setAddress(rs.getString("address"));
                // Get the date as a String and convert it
                String dateStr = rs.getString("date");
                if (dateStr != null && !dateStr.isEmpty()) {
                    try {
                        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                        Date date = format.parse(dateStr);
                        fournisseur.setDate(date);
                    } catch (Exception e) {
                        fournisseur.setDate(new Date());
                    }
                } else {
                    fournisseur.setDate(new Date());
                }
                fournisseur.setEstPayer(rs.getBoolean("estPayer"));
                result.add(fournisseur);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * Retrieves invoices filtered by payment status.
     * 
     * @param estPaye True to get paid invoices, false to get unpaid invoices
     * @return A list of invoices matching the payment status
     */
    public List<FactureDto> getFacturesByPayement(boolean estPaye) {
        return repository.checkPayementFacture(estPaye);
    }

    /**
     * Searches for suppliers by name criteria.
     * 
     * @param critere The search criteria (supplier name)
     * @return A list of suppliers matching the search criteria
     */
    public List<FournisseurDto> rechercherFournisseurs(String critere) {
        return repository.rechercher(critere);
    }

    /**
     * Searches for suppliers by date.
     * 
     * @param date The date to search for
     * @return A list of suppliers with the specified date
     */
    public List<FournisseurDto> rechercherFournisseursByDate(Date date) {
        return repository.rechercher(date);
    }

    /**
     * Calculates the total amount of all invoices with the specified payment status.
     * 
     * @param estPaye True to calculate total for paid invoices, false for unpaid invoices
     * @return The total amount
     */
    public double calculerMontantTotal(boolean estPaye) {
        return repository.calculeMontantTotal(estPaye);
    }

    /**
     * Calculates the total amount of invoices for a specific supplier with the specified payment status.
     * 
     * @param fournisseur The name of the supplier
     * @param estPaye True to calculate total for paid invoices, false for unpaid invoices
     * @return The total amount for the supplier, or 0.0 if an error occurs
     */
    public double calculerMontantFournisseur(String fournisseur, boolean estPaye) {
        try {
            return repository.calculeMontantTotal(estPaye);
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    /**
     * Calculates the total amount of all invoices for a specific supplier.
     * 
     * @param supplierId The ID of the supplier
     * @return The total amount for the supplier
     */
    public double calculateTotalAmountForSupplier(int supplierId) {
        return repository.calculateTotalAmountForSupplier(supplierId);
    }

    /**
     * Retrieves a list of unique suppliers, prioritizing those with the specified payment status.
     * Also calculates the total unpaid amount for each supplier.
     * 
     * @param estPaye If true, prioritizes suppliers with paid invoices; if false, prioritizes suppliers with unpaid invoices
     * @return A list of unique suppliers with calculated unpaid totals
     */
    public List<FournisseurDto> getUniqueFournisseurs(boolean estPaye) {
        List<FournisseurDto> allFournisseurs = getAllFournisseurs();

        Map<String, FournisseurDto> uniqueFournisseurs = new java.util.HashMap<>();

        allFournisseurs.stream()
            .filter(f -> f.isEstPayer() == estPaye)
            .forEach(f -> uniqueFournisseurs.put(f.getFournisseur(), f));

        allFournisseurs.forEach(f ->
            uniqueFournisseurs.putIfAbsent(f.getFournisseur(), f));

        // Calculate unpaid total for each supplier
        List<FournisseurDto> result = new ArrayList<>(uniqueFournisseurs.values());
        for (FournisseurDto fournisseur : result) {
            List<FactureDto> factures = repository.getFacturesForFournisseur(fournisseur.getId());
            double unpaidTotal = factures.stream()
                .filter(f -> !f.isEstPayer())
                .mapToDouble(FactureDto::getMontant)
                .sum();
            fournisseur.setTotalUnpaidAmount(unpaidTotal);
        }

        return result;
    }

    /**
     * Updates the payment status of an invoice in the database.
     * Also checks if all invoices for the supplier are paid and updates the supplier's payment status if needed.
     * Notifies observers of the payment status change.
     * 
     * @param invoice The invoice with the updated payment status
     */
    public void updatePaymentStatus(FactureDto invoice) {
        repository.updateInvoicePaymentStatus(invoice.getId(), invoice.isEstPayer());

        // Check if all invoices for this supplier are paid and update supplier status if needed
        updateSupplierPaymentStatusIfAllPaid(invoice.getFournisseurId());

        notifyObservers("PAYMENT_STATUS_CHANGE");
    }

    /**
     * Checks if all invoices for a supplier are paid and updates the supplier's payment status accordingly.
     * Notifies observers of the supplier payment status change.
     * 
     * @param supplierId The ID of the supplier to check
     */
    public void updateSupplierPaymentStatusIfAllPaid(int supplierId) {
        boolean allPaid = repository.areAllInvoicesPaidForSupplier(supplierId);
        repository.updateSupplierPaymentStatus(supplierId, allPaid);

        // Notify observers about the supplier payment status change
        notifyObservers("SUPPLIER_PAYMENT_STATUS_CHANGE");
    }

    /**
     * Retrieves all invoices for a specific supplier.
     * 
     * @param fournisseurId The ID of the supplier
     * @return A list of invoices for the specified supplier
     */
    public List<FactureDto> getFacturesForFournisseur(int fournisseurId) {
        return repository.getFacturesForFournisseur(fournisseurId);
    }

    /**
     * Converts this Facture object to a FactureDto object.
     * 
     * @return A FactureDto object containing the data from this Facture
     */
    public FactureDto convertirEnFactureDto() {
        FactureDto dto = new FactureDto();
        dto.setId(this.id);
        dto.setMontant(this.montant);
        dto.setTva((int) this.tva);
        dto.setEstPayer(this.estPayer);
        dto.setNomFournisseur(this.fournisseur);

        if (this.date != null && !this.date.isEmpty()) {
            try {
                SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
                Date dateObj = format.parse(this.date);
                dto.setDate(dateObj);
            } catch (ParseException e) {
                dto.setDate(new Date());
            }
        } else {
            dto.setDate(new Date());
        }
        return dto;
    }

    /**
     * Converts this Facture object to a FournisseurDto object.
     * 
     * @return A FournisseurDto object containing the supplier data from this Facture
     */
    public FournisseurDto convertirEnFournisseurDto() {
        FournisseurDto dto = new FournisseurDto();
        dto.setFournisseur(this.fournisseur);
        dto.setEstPayer(this.estPayer);
        dto.setAddress(this.adresseFournisseur);

        if (this.date != null && !this.date.isEmpty()) {
            try {
                SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
                Date dateObj = format.parse(this.date);
                dto.setDate(dateObj);
            } catch (ParseException e) {
                dto.setDate(new Date());
            }
        } else {
            dto.setDate(new Date());
        }
        return dto;
    }

    /**
     * Gets the supplier name.
     * 
     * @return The supplier name
     */
    public String getFournisseur() {
        return fournisseur;
    }

    /**
     * Sets the supplier name.
     * 
     * @param fournisseur The supplier name to set
     */
    public void setFournisseur(String fournisseur) {
        this.fournisseur = fournisseur;
    }

    /**
     * Gets the invoice amount.
     * 
     * @return The invoice amount
     */
    public double getMontant() {
        return montant;
    }

    /**
     * Sets the invoice amount.
     * 
     * @param montant The invoice amount to set
     */
    public void setMontant(double montant) {
        this.montant = montant;
    }

    /**
     * Gets the invoice date.
     * 
     * @return The invoice date as a string
     */
    public String getDate() {
        return date;
    }

    /**
     * Sets the invoice date.
     * 
     * @param date The invoice date to set
     */
    public void setDate(String date) {
        this.date = date;
    }

    /**
     * Gets the supplier address.
     * 
     * @return The supplier address
     */
    public String getAdresseFournisseur() {
        return adresseFournisseur;
    }

    /**
     * Sets the supplier address.
     * 
     * @param adresseFournisseur The supplier address to set
     */
    public void setAdresseFournisseur(String adresseFournisseur) {
        this.adresseFournisseur = adresseFournisseur;
    }

    /**
     * Gets the invoice ID.
     * 
     * @return The invoice ID
     */
    public String getIdFacture() {
        return idFacture;
    }

    /**
     * Sets the invoice ID.
     * 
     * @param idFacture The invoice ID to set
     */
    public void setIdFacture(String idFacture) {
        this.idFacture = idFacture;
    }

    /**
     * Gets the VAT amount.
     * 
     * @return The VAT amount
     */
    public double getTva() {
        return tva;
    }

    /**
     * Sets the VAT amount.
     * 
     * @param tva The VAT amount to set
     */
    public void setTva(double tva) {
        this.tva = tva;
    }

    /**
     * Checks if the invoice is paid.
     * 
     * @return true if the invoice is paid, false otherwise
     */
    public boolean isEstPayer() {
        return estPayer;
    }

}
