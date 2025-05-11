package esi.gestion.model;

import esi.gestion.model.dto.FactureDto;
import esi.gestion.model.dto.FournisseurDto;
import esi.gestion.model.observer.Observable;
import esi.gestion.model.observer.Observer;
import esi.gestion.model.repository.DatabaseRepository;
import net.sourceforge.tess4j.TesseractException;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Statement;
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
        this.estPayer = false; 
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
        return getAllFactures();
    }

    public double calculerMontantTotal(boolean estPaye) {
        return repository.calculeMontantTotal(estPaye);
    }

    public double calculerMontantFournisseur(String fournisseur, boolean estPaye) {
        try {
            return repository.calculeMontantTotal(estPaye);
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    public double calculateTotalAmountForSupplier(int supplierId) {
        return repository.calculateTotalAmountForSupplier(supplierId);
    }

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
     * Updates the payment status of an invoice in the database
     * @param invoice The invoice with the updated payment status
     */
    public void updatePaymentStatus(FactureDto invoice) {
        repository.updateInvoicePaymentStatus(invoice.getId(), invoice.isEstPayer());

        // Check if all invoices for this supplier are paid and update supplier status if needed
        updateSupplierPaymentStatusIfAllPaid(invoice.getFournisseurId());

        notifyObservers("PAYMENT_STATUS_CHANGE");
    }

    /**
     * Checks if all invoices for a supplier are paid and updates the supplier's payment status accordingly
     * @param supplierId The ID of the supplier to check
     */
    public void updateSupplierPaymentStatusIfAllPaid(int supplierId) {
        boolean allPaid = repository.areAllInvoicesPaidForSupplier(supplierId);
        repository.updateSupplierPaymentStatus(supplierId, allPaid);

        // Notify observers about the supplier payment status change
        notifyObservers("SUPPLIER_PAYMENT_STATUS_CHANGE");
    }

    public List<FactureDto> getFacturesForFournisseur(int fournisseurId) {
        return repository.getFacturesForFournisseur(fournisseurId);
    }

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
