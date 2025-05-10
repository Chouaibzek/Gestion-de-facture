package esi.gestion.view;

import esi.gestion.controller.FactureController;
import esi.gestion.model.dto.FactureDto;
import esi.gestion.model.dto.FournisseurDto;
import esi.gestion.model.observer.Observable;
import esi.gestion.model.observer.Observer;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ViewController implements Observer {
    @FXML
    private Label dropLabel;
    @FXML
    private TextArea resultTextArea;
    @FXML
    private TableView<FournisseurDto> factureTable;
    @FXML
    private TableView<FactureDto> produitTable;
    @FXML
    private TableColumn<FournisseurDto, String> colFournisseur;
    @FXML
    private TableColumn<FournisseurDto, String> colId;
    @FXML
    private TableColumn<FournisseurDto, Boolean> colTVA;
    @FXML
    private TableColumn<FournisseurDto, String> colAdresse;
    @FXML
    private TableColumn<FactureDto, Integer> colProduitNom;
    @FXML
    private TableColumn<FactureDto, Date> colProduitPrix;
    @FXML
    private TableColumn<FactureDto, Double> colProduitQuantite;
    @FXML
    private TableColumn<FactureDto, Integer> colTva;
    @FXML
    private TableColumn<FactureDto, Boolean> colEstPaye;
    @FXML
    private Label montantTotalLabel;
    @FXML
    private Label customerLabel; 
    @FXML
    private TextField searchField;
    @FXML
    private Button searchButton;
    @FXML
    private CheckBox checkImpayees;
    @FXML
    private Button togglePaymentButton;
    @FXML
    private Label nombreFacturesLabel;

    private FactureController factureController;
    private boolean currentInvoicePaidStatus = false;
    private FactureDto currentSelectedInvoice = null;

    public void initialize() {
        setupDragAndDrop();
        setupTableColumns();
        
        if (customerLabel != null) {
            customerLabel.setText("Client: Aucun sélectionné");
        }
        
        // Initialize toggle payment button as disabled until an invoice is selected
        if (togglePaymentButton != null) {
            togglePaymentButton.setDisable(true);
            togglePaymentButton.setText("Sélectionnez une facture");
        }
    }

    public void init() {
        chargerFactures();
        chargerFournisseurs();
        setupEventHandlers();
    }

    @Override
    public void update(Observable observable, Object data) {
        Platform.runLater(() -> {
            if (data instanceof String) {
                String message = (String) data;
                if (message.startsWith("IMPORT_SUCCESS:")) {
                    String path = message.substring(15);
                    String fileName = new File(path).getName();
                    resultTextArea.appendText("Facture " + fileName + " importée avec succès\n");
                    chargerFactures();
                    chargerFournisseurs();
                    
                    // Update the right panel if a supplier is selected
                    FournisseurDto selectedSupplier = factureTable.getSelectionModel().getSelectedItem();
                    if (selectedSupplier != null) {
                        refreshInvoicesForSelectedSupplier(selectedSupplier);
                    }
                }
                else if (message.startsWith("IMPORT_ERROR:")) {
                    String[] parts = message.substring(13).split(":", 2);
                    String path = parts[0];
                    String error = parts.length > 1 ? parts[1] : "Erreur inconnue";
                    String fileName = new File(path).getName();
                    resultTextArea.appendText("Erreur lors de l'importation de " + fileName + ": " + error + "\n");
                }
                else {
                    switch (message) {
                        case "SAVE":
                        case "IMPORT":
                        case "PAYMENT_STATUS_CHANGE":
                            chargerFactures();
                            chargerFournisseurs();
                            // Update the right panel if a supplier is selected
                            FournisseurDto selectedSupplier = factureTable.getSelectionModel().getSelectedItem();
                            if (selectedSupplier != null) {
                                refreshInvoicesForSelectedSupplier(selectedSupplier);
                            }
                            break;
                        default:
                            chargerFactures();
                            chargerFournisseurs();
                            // Update the right panel if a supplier is selected
                            FournisseurDto defaultSelectedSupplier = factureTable.getSelectionModel().getSelectedItem();
                            if (defaultSelectedSupplier != null) {
                                refreshInvoicesForSelectedSupplier(defaultSelectedSupplier);
                            }
                            break;
                    }
                }
            }
        });
    }

    private void setupTableColumns() {
        colFournisseur.setCellValueFactory(new PropertyValueFactory<>("fournisseur"));
        
        // Set the date column to show the total unpaid amount for each supplier
        colId.setCellValueFactory(cellData -> {
            double unpaidAmount = cellData.getValue().getTotalUnpaidAmount();
            return new javafx.beans.property.SimpleStringProperty(String.format("%.2f €", unpaidAmount));
        });
        
        colTVA.setCellValueFactory(new PropertyValueFactory<>("estPayer"));
        
        // Restore the address column to show the supplier's address
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("address"));

        colProduitNom.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProduitPrix.setCellValueFactory(new PropertyValueFactory<>("date"));
        colProduitQuantite.setCellValueFactory(new PropertyValueFactory<>("montant"));
        colTva.setCellValueFactory(new PropertyValueFactory<>("tva"));
        colEstPaye.setCellValueFactory(new PropertyValueFactory<>("estPayer"));

        // Set up click event handlers for the tables
        factureTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                // Update the customer label with the selected supplier name
                customerLabel.setText("Client: " + newValue.getFournisseur());
                
                refreshInvoicesForSelectedSupplier(newValue);
                
                currentSelectedInvoice = null;
                togglePaymentButton.setDisable(true);
            } else {
                // Reset customer label when no supplier is selected
                customerLabel.setText("Client: Aucun sélectionné");
                produitTable.getItems().clear();
                montantTotalLabel.setText("0.00 €");
                nombreFacturesLabel.setText("0");
                currentSelectedInvoice = null;
                togglePaymentButton.setDisable(true);
            }
        });
        
        // Add selection listener for the invoice table to update payment toggle button
        produitTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                // Update current selection
                currentSelectedInvoice = newSelection;
                currentInvoicePaidStatus = newSelection.isEstPayer();
                
                // Update button state
                togglePaymentButton.setDisable(false);
                updatePaymentButtonStyle();
            } else {
                // No selection, disable the button
                currentSelectedInvoice = null;
                togglePaymentButton.setDisable(true);
                togglePaymentButton.setText("Sélectionnez une facture");
                togglePaymentButton.setStyle("-fx-background-color: #d1d5db; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 12; -fx-min-width: 100;");
            }
        });
    }

    private void filtrerFacturesParFournisseurId(int fournisseurId) {
        System.out.println("Filtering invoices for supplier ID: " + fournisseurId);
        List<FactureDto> factures = factureController.getFacturesForFournisseur(fournisseurId);
        System.out.println("Found " + factures.size() + " invoice(s) for this supplier");
        ObservableList<FactureDto> facturesObservable = FXCollections.observableArrayList(factures);
        produitTable.setItems(facturesObservable);
    }

    private void updateMontantTotal(int supplierId) {
        double montantTotal = factureController.calculateTotalAmountForSupplier(supplierId);
        montantTotalLabel.setText(String.format("%.2f €", montantTotal));
    }

    private void updateMontantTotal(String fournisseur) {
        List<FournisseurDto> fournisseurs = factureController.getUniqueFournisseurs(false);
        for (FournisseurDto f : fournisseurs) {
            if (f.getFournisseur().equals(fournisseur)) {
                updateMontantTotal(f.getId());
                return;
            }
        }
        double montantTotal = factureController.calculerMontantFournisseur(fournisseur, false);
        montantTotalLabel.setText(String.format("%.2f €", montantTotal));
    }

    private void setupEventHandlers() {
        searchButton.setOnAction(event -> {
            String critere = searchField.getText();
            if (critere != null && !critere.isEmpty()) {
                try {
                    SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
                    Date date = format.parse(critere);
                    List<FournisseurDto> resultatsFournisseurs = factureController.rechercherFournisseursByDate(date);
                    
                    Map<String, FournisseurDto> uniqueSupplierMap = new HashMap<>();
                    resultatsFournisseurs.forEach(f -> {
                        uniqueSupplierMap.putIfAbsent(f.getFournisseur(), f);
                    });
                    
                    List<FournisseurDto> fournisseursUniques = new ArrayList<>(uniqueSupplierMap.values());
                    factureTable.setItems(FXCollections.observableArrayList(fournisseursUniques));
                    
                    produitTable.getItems().clear();
                    if (!fournisseursUniques.isEmpty()) {
                        FournisseurDto premierFournisseur = fournisseursUniques.get(0);
                        List<FactureDto> facturesDuFournisseur = factureController.getFacturesForFournisseur(premierFournisseur.getId());
                        List<FactureDto> facturesUniques = facturesDuFournisseur.stream()
                                .distinct()
                                .collect(Collectors.toList());
                        produitTable.setItems(FXCollections.observableArrayList(facturesUniques));
                        refreshInvoicesForSelectedSupplier(premierFournisseur);
                    }
                } catch (ParseException e) {
                    List<FournisseurDto> resultatsFournisseurs = factureController.rechercherFournisseurs(critere);
                    
                    Map<String, FournisseurDto> uniqueSupplierMap = new HashMap<>();
                    resultatsFournisseurs.forEach(f -> {
                        uniqueSupplierMap.putIfAbsent(f.getFournisseur(), f);
                    });
                    
                    List<FournisseurDto> fournisseursUniques = new ArrayList<>(uniqueSupplierMap.values());
                    factureTable.setItems(FXCollections.observableArrayList(fournisseursUniques));
                    
                    produitTable.getItems().clear();
                    if (!fournisseursUniques.isEmpty()) {
                        FournisseurDto premierFournisseur = fournisseursUniques.get(0);
                        List<FactureDto> facturesDuFournisseur = factureController.getFacturesForFournisseur(premierFournisseur.getId());
                        List<FactureDto> facturesUniques = facturesDuFournisseur.stream()
                                .distinct()
                                .collect(Collectors.toList());
                        produitTable.setItems(FXCollections.observableArrayList(facturesUniques));
                        refreshInvoicesForSelectedSupplier(premierFournisseur);
                    }
                }
            } else {
                chargerFournisseurs();
                chargerFactures();
            }
        });

        // Toggle payment button event handler
        togglePaymentButton.setOnAction(event -> {
            if (currentSelectedInvoice != null) {
                // Toggle the payment status
                currentInvoicePaidStatus = !currentInvoicePaidStatus;
                
                // Update button appearance
                updatePaymentButtonStyle();
                
                // Update the invoice in the database
                currentSelectedInvoice.setEstPayer(currentInvoicePaidStatus);
                factureController.updatePaymentStatus(currentSelectedInvoice);
                
                // Update the table cell display immediately without re-fetching from DB
                int selectedIndex = produitTable.getSelectionModel().getSelectedIndex();
                if (selectedIndex >= 0) {
                    produitTable.refresh();
                }
                
                // If showing unpaid only, remove this item if it's now paid
                if (checkImpayees.isSelected() && currentInvoicePaidStatus) {
                    ObservableList<FactureDto> items = produitTable.getItems();
                    items.remove(currentSelectedInvoice);
                    produitTable.setItems(items);
                    
                    // Clear selection as the item is now removed
                    currentSelectedInvoice = null;
                    togglePaymentButton.setDisable(true);
                    togglePaymentButton.setText("Sélectionnez une facture");
                    togglePaymentButton.setStyle("-fx-background-color: #d1d5db; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 12; -fx-min-width: 100;");
                }
            }
        });

        checkImpayees.setOnAction(event -> {
            boolean montrerImpayees = checkImpayees.isSelected();
            List<FournisseurDto> fournisseurs = factureController.getUniqueFournisseurs(!montrerImpayees);
            factureTable.setItems(FXCollections.observableArrayList(fournisseurs));
            List<FactureDto> factures = factureController.getFacturesByPayement(!montrerImpayees);
            List<FactureDto> facturesUniques = factures.stream()
                    .distinct()
                    .collect(Collectors.toList());
            produitTable.setItems(FXCollections.observableArrayList(facturesUniques));
        });
    }

    private void setupDragAndDrop() {
        dropLabel.setOnDragOver(this::handleDragOver);
        dropLabel.setOnDragDropped(this::handleDragDropped);
        dropLabel.setOnDragEntered(event -> {
            dropLabel.setStyle("-fx-border-color: #4d90fe; -fx-border-style: dashed; -fx-border-width: 2px; -fx-background-color: #e8f0fe;");
        });
        dropLabel.setOnDragExited(event -> {
            dropLabel.setStyle("-fx-border-color: #cccccc; -fx-border-style: dashed; -fx-border-width: 2px;");
        });
    }

    private void handleDragOver(DragEvent event) {
        if (event.getDragboard().hasFiles()) {
            List<File> files = event.getDragboard().getFiles();
            boolean hasPdf = files.stream().anyMatch(file -> file.getName().toLowerCase().endsWith(".pdf"));
            if (hasPdf) {
                event.acceptTransferModes(TransferMode.COPY);
            }
        }
        event.consume();
    }

    private void handleDragDropped(DragEvent event) {
        Dragboard db = event.getDragboard();
        boolean success = false;
        if (db.hasFiles()) {
            List<String> pdfFiles = db.getFiles().stream()
                    .filter(file -> file.getName().toLowerCase().endsWith(".pdf"))
                    .map(File::getAbsolutePath)
                    .collect(Collectors.toList());
            if (!pdfFiles.isEmpty()) {
                resultTextArea.setText("Traitement de " + pdfFiles.size() + " fichiers...");
                factureController.importerFacturesAsync(pdfFiles);
                success = true;
            }
        }
        event.setDropCompleted(success);
        event.consume();
    }

    private void processFile(File file) {
        try {
            resultTextArea.setText("Traitement du fichier " + file.getName() + "...");
            FactureDto factureDto = factureController.importerFacture(file.getAbsolutePath());
            if (factureDto == null) {
                resultTextArea.setText("Erreur: Impossible de traiter la facture.");
                return;
            }

            // Save and refresh tables to show updated totals immediately
            // Create a supplier DTO for the invoice if needed
            FournisseurDto fournisseurDto = new FournisseurDto();
            fournisseurDto.setFournisseur(factureDto.getNomFournisseur());
            fournisseurDto.setId(factureDto.getFournisseurId());
            
            factureController.sauvegarderFacture(factureDto, fournisseurDto);
            chargerFactures();
            chargerFournisseurs();
            
            // If the supplier of this invoice is the currently selected one, update the right panel
            FournisseurDto selectedSupplier = factureTable.getSelectionModel().getSelectedItem();
            if (selectedSupplier != null && selectedSupplier.getFournisseur().equals(factureDto.getNomFournisseur())) {
                refreshInvoicesForSelectedSupplier(selectedSupplier);
            }

            resultTextArea.setText("Facture sauvegardée avec succès !");
            new Thread(() -> {
                try {
                    Thread.sleep(3000);
                    Platform.runLater(() -> {
                        resultTextArea.clear();
                    });
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        } catch (Exception e) {
            resultTextArea.setText("Erreur : " + e.getMessage());
            new Thread(() -> {
                try {
                    Thread.sleep(5000);
                    Platform.runLater(() -> {
                        resultTextArea.clear();
                    });
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }

    public void chargerFactures() {
        List<FactureDto> factures = factureController.getAllFactures();
        produitTable.getItems().clear();

        // If there's a selected supplier, refresh their data
        FournisseurDto selectedSupplier = factureTable.getSelectionModel().getSelectedItem();
        if (selectedSupplier != null) {
            refreshInvoicesForSelectedSupplier(selectedSupplier);
        }
    }

    public void chargerFournisseurs() {
        boolean montrerImpayees = checkImpayees != null && checkImpayees.isSelected();
        List<FournisseurDto> fournisseurs = factureController.getUniqueFournisseurs(!montrerImpayees);
        ObservableList<FournisseurDto> fournisseursObservable = FXCollections.observableArrayList(fournisseurs);
        factureTable.setItems(fournisseursObservable);
        
        if (customerLabel != null) {
            customerLabel.setText("Client: Aucun sélectionné");
        }
    }

    private void updateMontantTotal() {
        boolean montrerImpayees = checkImpayees != null && checkImpayees.isSelected();
        double montantTotal = factureController.calculerMontantTotal(!montrerImpayees);
        montantTotalLabel.setText(String.format("%.2f €", montantTotal));
    }

    /**
     * Updates the button style based on the current payment status
     */
    private void updatePaymentButtonStyle() {
        if (currentInvoicePaidStatus) {
            // Green for paid
            togglePaymentButton.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 12; -fx-min-width: 100;");
            togglePaymentButton.setText("Payée");
        } else {
            // Gray for unpaid
            togglePaymentButton.setStyle("-fx-background-color: #d1d5db; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 12; -fx-min-width: 100;");
            togglePaymentButton.setText("Non payée");
        }
    }
    
    /**
     * Reloads the invoice table with the current filter settings
     */
    private void reloadInvoiceTable() {
        if (checkImpayees.isSelected()) {
            // Only show unpaid invoices
            List<FactureDto> factures = factureController.getFacturesByPayement(false);
            List<FactureDto> facturesUniques = factures.stream()
                    .distinct()
                    .collect(Collectors.toList());
            produitTable.setItems(FXCollections.observableArrayList(facturesUniques));
        } else {
            // Show all invoices
            chargerFactures();
        }
    }

    private void refreshInvoicesForSelectedSupplier(FournisseurDto selectedSupplier) {
        List<FactureDto> factures = factureController.getFacturesForFournisseur(selectedSupplier.getId());
        List<FactureDto> facturesUniques = factures.stream()
                .distinct()
                .collect(Collectors.toList());
        produitTable.setItems(FXCollections.observableArrayList(facturesUniques));
        
        // Calculate and display only the unpaid invoices total
        double unpaidTotal = facturesUniques.stream()
                .filter(f -> !f.isEstPayer())
                .mapToDouble(FactureDto::getMontant)
                .sum();
        montantTotalLabel.setText(String.format("%.2f €", unpaidTotal));
        
        // Count only unpaid invoices for the display
        long unpaidCount = facturesUniques.stream()
                .filter(f -> !f.isEstPayer())
                .count();
        nombreFacturesLabel.setText(String.valueOf(unpaidCount));
    }

    public void setController(FactureController factureController) {
        this.factureController = factureController;
    }
}
