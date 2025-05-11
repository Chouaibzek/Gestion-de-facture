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

/**
 * Controller class for the application's view.
 * Handles user interface interactions, displays data, and implements the Observer pattern
 * to receive updates from the model.
 */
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

    /**
     * Initializes the view components.
     * This method is automatically called by JavaFX after the FXML file is loaded.
     * Sets up drag and drop functionality, table columns, and default UI states.
     */
    public void initialize() {
        setupDragAndDrop();
        setupTableColumns();

        if (customerLabel != null) {
            customerLabel.setText("Fournisseur: Aucun sélectionné");
        }

        // Set the checkbox to be unchecked by default and disabled until a supplier is selected
        if (checkImpayees != null) {
            checkImpayees.setSelected(false);
            checkImpayees.setDisable(true);
        }

        // Initialize toggle payment button as disabled until an invoice is selected
        if (togglePaymentButton != null) {
            setToggleButtonDisabledState();
        }
    }

    /**
     * Initializes the view with data.
     * This method is called after the controller is set.
     * Loads suppliers, sets up event handlers, and clears the invoice table.
     */
    public void init() {
        // Only load suppliers initially, invoices will be loaded when a supplier is selected
        chargerFournisseurs();
        setupEventHandlers();

        // Clear the invoice table initially
        produitTable.getItems().clear();
        montantTotalLabel.setText("0.00 €");
        nombreFacturesLabel.setText("0");
    }

    /**
     * Updates the view when notified of changes in the observed objects.
     * Handles different types of notifications and updates the UI accordingly.
     * This method is part of the Observer pattern implementation.
     * 
     * @param observable The observable object that triggered the update
     * @param data The data passed from the observable object
     */
    @Override
    public void update(Observable observable, Object data) {
        Platform.runLater(() -> {
            if (data instanceof String) {
                String message = (String) data;
                if (message.startsWith("IMPORT_SUCCESS:")) {
                    handleImportSuccess(message.substring(15));
                }
                else if (message.startsWith("IMPORT_ERROR:")) {
                    handleImportError(message.substring(13));
                }
                else {
                    // Handle all other cases with a single code path
                    refreshAllData();
                }
            }
        });
    }

    /**
     * Handles successful import of invoice files
     * @param path Path of the successfully imported file
     */
    private void handleImportSuccess(String path) {
        String fileName = new File(path).getName();
        resultTextArea.appendText("Facture " + fileName + " importée avec succès\n");
        refreshAllData();
    }

    /**
     * Handles import errors for invoice files
     * @param errorMessage Error message containing path and error details
     */
    private void handleImportError(String errorMessage) {
        String[] parts = errorMessage.split(":", 2);
        String path = parts[0];
        String error = parts.length > 1 ? parts[1] : "Erreur inconnue";
        String fileName = new File(path).getName();
        resultTextArea.appendText("Erreur lors de l'importation de " + fileName + ": " + error + "\n");
    }

    /**
     * Refreshes all data and updates UI components
     */
    private void refreshAllData() {
        chargerFactures();
        chargerFournisseurs();
        
        // Update the right panel if a supplier is selected
        FournisseurDto selectedSupplier = factureTable.getSelectionModel().getSelectedItem();
        if (selectedSupplier != null) {
            refreshInvoicesForSelectedSupplier(selectedSupplier);
        }
        
        // Explicitly refresh the table view to ensure UI updates
        factureTable.refresh();
    }

    /**
     * Sets up the table columns for both the supplier and invoice tables.
     * Configures cell factories, cell value factories, and selection listeners.
     * This method is responsible for the visual representation of data in the tables.
     */
    private void setupTableColumns() {
        colFournisseur.setCellValueFactory(new PropertyValueFactory<>("fournisseur"));

        // Set the date column to show the total unpaid amount for each supplier
        colId.setCellValueFactory(cellData -> {
            double unpaidAmount = cellData.getValue().getTotalUnpaidAmount();
            return new javafx.beans.property.SimpleStringProperty(String.format("%.2f €", unpaidAmount));
        });

        // Set up the payment status column for suppliers
        colTVA.setCellValueFactory(new PropertyValueFactory<>("estPayer"));
        colTVA.setCellFactory(column -> new TableCell<FournisseurDto, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    setTooltip(null);
                } else {
                    setText(item ? "Toutes payées" : "Impayées");

                    if (item) {
                        setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-background-color: #10b981; -fx-background-radius: 4; -fx-padding: 2 8;"); // Green for paid
                        setTooltip(new Tooltip("Toutes les factures de ce fournisseur sont payées"));
                    } else {
                        setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-background-color: #e11d48; -fx-background-radius: 4; -fx-padding: 2 8;"); // Red for unpaid
                        setTooltip(new Tooltip("Ce fournisseur a des factures impayées"));
                    }
                }
            }
        });

        // Restore the address column to show the supplier's address
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("address"));

        colProduitNom.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProduitPrix.setCellValueFactory(new PropertyValueFactory<>("date"));
        colProduitQuantite.setCellValueFactory(new PropertyValueFactory<>("montant"));
        colTva.setCellValueFactory(new PropertyValueFactory<>("tva"));
        colEstPaye.setCellValueFactory(new PropertyValueFactory<>("estPayer"));

        // Add a custom cell factory for the payment status column to display a visual indicator and make it clickable
        colEstPaye.setCellFactory(column -> new TableCell<FactureDto, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    setTooltip(null);
                    setOnMouseClicked(null);
                } else {
                    // Display payment status with action hint
                    setText(item ? "Payée" : "Impayée");

                    // Set text color and background based on payment status
                    if (item) {
                        setStyle("-fx-text-fill: white; -fx-cursor: hand; -fx-font-weight: bold; -fx-background-color: #10b981; -fx-background-radius: 4; -fx-padding: 2 8;"); // Green for paid
                        setTooltip(new Tooltip("Cliquez pour marquer comme impayée"));
                    } else {
                        setStyle("-fx-text-fill: white; -fx-cursor: hand; -fx-font-weight: bold; -fx-background-color: #e11d48; -fx-background-radius: 4; -fx-padding: 2 8;"); // Red for unpaid
                        setTooltip(new Tooltip("Cliquez pour marquer comme payée"));
                    }

                    // Add click event handler to toggle payment status
                    setOnMouseClicked(event -> {
                        FactureDto invoice = getTableView().getItems().get(getIndex());
                        boolean newStatus = !invoice.isEstPayer();
                        invoice.setEstPayer(newStatus);

                        // Update the invoice in the database
                        factureController.updatePaymentStatus(invoice);

                        // Update the table cell display immediately without re-fetching from DB
                        getTableView().refresh();

                        // Explicitly refresh the supplier table to show updated payment status
                        chargerFournisseurs();
                        // Explicitly refresh the table view to ensure UI updates
                        factureTable.refresh();

                        // If showing unpaid only, remove this item if it's now paid
                        if (checkImpayees.isSelected() && newStatus) {
                            ObservableList<FactureDto> items = getTableView().getItems();
                            items.remove(invoice);
                            getTableView().setItems(items);

                            // Clear selection if this was the selected invoice
                            if (currentSelectedInvoice != null && currentSelectedInvoice.getId() == invoice.getId()) {
                                currentSelectedInvoice = null;
                                setToggleButtonDisabledState();
                            }
                        }
                    });
                }
            }
        });

        // Set up click event handlers for the tables
        factureTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                // Update the customer label with the selected supplier name
                customerLabel.setText("Fournisseur: " + newValue.getFournisseur());

                // Enable the checkbox when a supplier is selected
                if (checkImpayees != null) {
                    checkImpayees.setDisable(false);
                }

                // Add visual indication of the selected supplier
                factureTable.setStyle("-fx-selection-bar: #2563eb; -fx-selection-bar-non-focused: #93c5fd;");

                // Add visual indication for the invoice table
                produitTable.setStyle("-fx-selection-bar: #2563eb; -fx-selection-bar-non-focused: #93c5fd;");

                refreshInvoicesForSelectedSupplier(newValue);

                currentSelectedInvoice = null;
                togglePaymentButton.setDisable(true);
            } else {
                // Reset customer label when no supplier is selected
                customerLabel.setText("Fournisseur: Aucun sélectionné");

                // Disable the checkbox when no supplier is selected
                if (checkImpayees != null) {
                    checkImpayees.setDisable(true);
                }

                // Reset the supplier table style
                factureTable.setStyle("");

                // Reset the invoice table
                produitTable.getItems().clear();
                produitTable.setStyle("");
                montantTotalLabel.setText("0.00 €");
                nombreFacturesLabel.setText("0");

                // Reset the selection
                currentSelectedInvoice = null;
                setToggleButtonDisabledState();
            }
        });

        produitTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                // Update current selection
                currentSelectedInvoice = newSelection;
                currentInvoicePaidStatus = newSelection.isEstPayer();

                // Update button states
                togglePaymentButton.setDisable(false);
                updatePaymentButtonStyle();
            } else {
                // No selection, disable the buttons
                currentSelectedInvoice = null;
                setToggleButtonDisabledState();
            }
        });
    }

    /**
     * Sets up event handlers for UI components.
     * Configures actions for the search button, toggle payment button, and unpaid invoices checkbox.
     * These event handlers define the interactive behavior of the application.
     */
    private void setupEventHandlers() {
        searchButton.setOnAction(event -> {
            String critere = searchField.getText();
            if (critere != null && !critere.isEmpty()) {
                performSearch(critere);
            } else {
                refreshAllData();
            }
        });

        // Toggle payment button event handler
        togglePaymentButton.setOnAction(event -> {
            if (currentSelectedInvoice != null) {
                toggleInvoicePaymentStatus();
            }
        });

        checkImpayees.setOnAction(event -> {
            // Get the currently selected supplier
            FournisseurDto selectedSupplier = factureTable.getSelectionModel().getSelectedItem();

            if (selectedSupplier != null) {
                // If a supplier is selected, only filter invoices for that supplier
                refreshInvoicesForSelectedSupplier(selectedSupplier);
            } else {
                // If no supplier is selected, the checkbox should be disabled anyway
                // but just in case, clear the invoice table
                clearInvoiceTable();
            }

            // Refresh the supplier table to ensure UI updates
            factureTable.refresh();
        });
    }

    /**
     * Performs a search based on the given criteria
     * @param critere Search criteria (date or text)
     */
    private void performSearch(String critere) {
        List<FournisseurDto> fournisseursUniques;
        
        try {
            // Try to parse as date first
            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
            Date date = format.parse(critere);
            fournisseursUniques = getUniqueSuppliers(factureController.rechercherFournisseursByDate(date));
        } catch (ParseException e) {
            // If date parsing fails, search as text
            fournisseursUniques = getUniqueSuppliers(factureController.rechercherFournisseurs(critere));
        }
        
        // Update supplier table with search results
        factureTable.setItems(FXCollections.observableArrayList(fournisseursUniques));
        
        // Clear and update invoice table if suppliers found
        produitTable.getItems().clear();
        if (!fournisseursUniques.isEmpty()) {
            FournisseurDto premierFournisseur = fournisseursUniques.get(0);
            updateInvoiceTableForSupplier(premierFournisseur);
        }
    }
    
    /**
     * Extracts unique suppliers from a list of suppliers
     * @param suppliers List of suppliers that may contain duplicates
     * @return List of unique suppliers
     */
    private List<FournisseurDto> getUniqueSuppliers(List<FournisseurDto> suppliers) {
        Map<String, FournisseurDto> uniqueSupplierMap = new HashMap<>();
        suppliers.forEach(f -> uniqueSupplierMap.putIfAbsent(f.getFournisseur(), f));
        return new ArrayList<>(uniqueSupplierMap.values());
    }
    
    /**
     * Updates the invoice table for a specific supplier
     * @param supplier Supplier whose invoices should be displayed
     */
    private void updateInvoiceTableForSupplier(FournisseurDto supplier) {
        List<FactureDto> facturesDuFournisseur = factureController.getFacturesForFournisseur(supplier.getId());
        List<FactureDto> facturesUniques = facturesDuFournisseur.stream()
                .distinct()
                .collect(Collectors.toList());
        produitTable.setItems(FXCollections.observableArrayList(facturesUniques));
        refreshInvoicesForSelectedSupplier(supplier);
    }
    
    /**
     * Toggles the payment status of the currently selected invoice
     */
    private void toggleInvoicePaymentStatus() {
        // Toggle the payment status
        currentInvoicePaidStatus = !currentInvoicePaidStatus;

        // Update button appearance
        updatePaymentButtonStyle();

        // Update the invoice in the database
        currentSelectedInvoice.setEstPayer(currentInvoicePaidStatus);
        factureController.updatePaymentStatus(currentSelectedInvoice);

        // Update the table cell display immediately without re-fetching from DB
        produitTable.refresh();

        // Explicitly refresh the supplier table to show updated payment status
        chargerFournisseurs();
        
        // If showing unpaid only, remove this item if it's now paid
        if (checkImpayees.isSelected() && currentInvoicePaidStatus) {
            ObservableList<FactureDto> items = produitTable.getItems();
            items.remove(currentSelectedInvoice);
            produitTable.setItems(items);

            // Clear selection as the item is now removed
            currentSelectedInvoice = null;
            setToggleButtonDisabledState();
        }
    }

    /**
     * Sets up drag and drop functionality for PDF files.
     * Configures event handlers for drag over, drag entered, drag exited, and drag dropped events.
     * This allows users to import invoices by dragging PDF files onto the application.
     */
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

    /**
     * Handles the drag over event for PDF files.
     * Checks if the dragged files include PDF files and accepts them for transfer.
     * 
     * @param event The drag event
     */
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

    /**
     * Handles the drag dropped event for PDF files.
     * Processes the dropped PDF files and initiates the asynchronous import process.
     * 
     * @param event The drag event
     */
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

    /**
     * Loads invoices for the selected supplier if any.
     * If no supplier is selected, it clears the invoice table and resets related UI elements.
     */
    public void chargerFactures() {
        // Only load invoices if a supplier is selected
        FournisseurDto selectedSupplier = factureTable.getSelectionModel().getSelectedItem();
        if (selectedSupplier != null) {
            refreshInvoicesForSelectedSupplier(selectedSupplier);
        } else {
            clearInvoiceTable();
        }
    }
    
    /**
     * Clears the invoice table and resets related UI elements
     */
    private void clearInvoiceTable() {
        produitTable.getItems().clear();
        montantTotalLabel.setText("0.00 €");
        nombreFacturesLabel.setText("0");
    }

    /**
     * Loads the suppliers table with the list of suppliers.
     * If the 'show unpaid' checkbox is checked, only suppliers with unpaid invoices are loaded.
     * If a supplier was previously selected, it is re-selected after loading the new list.
     * If the supplier is no longer in the list, the first supplier is selected.
     * If the list is empty, the customer label is reset.
     */
    public void chargerFournisseurs() {
        boolean montrerImpayees = checkImpayees != null && checkImpayees.isSelected();
        List<FournisseurDto> fournisseurs = factureController.getUniqueFournisseurs(!montrerImpayees);

        // Remember the currently selected supplier
        FournisseurDto selectedSupplier = factureTable.getSelectionModel().getSelectedItem();
        int selectedIndex = factureTable.getSelectionModel().getSelectedIndex();

        ObservableList<FournisseurDto> fournisseursObservable = FXCollections.observableArrayList(fournisseurs);
        factureTable.setItems(fournisseursObservable);

        // Restore the selection if possible
        if (selectedSupplier != null) {
            // Try to find the same supplier in the new list
            for (int i = 0; i < fournisseurs.size(); i++) {
                if (fournisseurs.get(i).getId() == selectedSupplier.getId()) {
                    factureTable.getSelectionModel().select(i);
                    return;
                }
            }

            // If we couldn't find the same supplier, try to select the same index
            if (selectedIndex >= 0 && selectedIndex < fournisseurs.size()) {
                factureTable.getSelectionModel().select(selectedIndex);
            } else if (!fournisseurs.isEmpty()) {
                // If all else fails, select the first supplier
                factureTable.getSelectionModel().select(0);
            } else {
                // If there are no suppliers, reset the customer label
                if (customerLabel != null) {
                    customerLabel.setText("Fournisseur: Aucun sélectionné");
                }
            }
        } else {
            // If no supplier was selected, reset the customer label
            if (customerLabel != null) {
                customerLabel.setText("Fournisseur: Aucun sélectionné");
            }
        }
    }

    /**
     * Updates the button style based on the current payment status
     */
    private void updatePaymentButtonStyle() {
        String baseStyle = "-fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-min-width: 150; "
                + "-fx-padding: 8 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 3, 0, 0, 1); -fx-cursor: hand;";
        
        if (currentInvoicePaidStatus) {
            // Green for paid - button will mark as unpaid
            togglePaymentButton.setStyle("-fx-background-color: #10b981; " + baseStyle);
            togglePaymentButton.setText("Marquer comme impayée");
            togglePaymentButton.setTooltip(new Tooltip("Cliquez pour marquer cette facture comme impayée"));
        } else {
            // Red for unpaid - button will mark as paid
            togglePaymentButton.setStyle("-fx-background-color: #e11d48; " + baseStyle);
            togglePaymentButton.setText("Marquer comme payée");
            togglePaymentButton.setTooltip(new Tooltip("Cliquez pour marquer cette facture comme payée"));
        }

        // Refresh tables to reflect updated status
        factureTable.refresh();
    }

    /**
     * Sets the toggle payment button to its disabled state with appropriate styling
     */
    private void setToggleButtonDisabledState() {
        togglePaymentButton.setDisable(true);
        togglePaymentButton.setText("Sélectionnez une facture");
        togglePaymentButton.setStyle("-fx-background-color: #94a3b8; -fx-text-fill: white; -fx-font-weight: bold; " 
                + "-fx-background-radius: 20; -fx-min-width: 150; -fx-padding: 8 15; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 3, 0, 0, 1); -fx-opacity: 0.8; -fx-cursor: not-allowed;");
        togglePaymentButton.setTooltip(new Tooltip("Sélectionnez d'abord une facture pour modifier son statut de paiement"));
    }

    /**
     * Updates the invoice table with the unique invoices for the selected supplier,
     * and filters by payment status if the checkbox is selected.
     * Calculates the total unpaid amount and count of unpaid invoices.
     * @param selectedSupplier The selected supplier
     */
    private void refreshInvoicesForSelectedSupplier(FournisseurDto selectedSupplier) {
        List<FactureDto> factures = factureController.getFacturesForFournisseur(selectedSupplier.getId());
        List<FactureDto> facturesUniques = factures.stream()
                .distinct()
                .collect(Collectors.toList());

        // Filter by payment status if checkbox is selected
        boolean montrerImpayees = checkImpayees != null && checkImpayees.isSelected();
        if (montrerImpayees) {
            facturesUniques = facturesUniques.stream()
                    .filter(f -> !f.isEstPayer())
                    .collect(Collectors.toList());
        }

        produitTable.setItems(FXCollections.observableArrayList(facturesUniques));

        // Calculate totals for unpaid invoices
        updateInvoiceSummary(facturesUniques);
    }
    
    /**
     * Updates the invoice summary (total amount and count)
     * @param invoices List of invoices to calculate summary for
     */
    private void updateInvoiceSummary(List<FactureDto> invoices) {
        // Calculate and display only the unpaid invoices total
        double unpaidTotal = invoices.stream()
                .filter(f -> !f.isEstPayer())
                .mapToDouble(FactureDto::getMontant)
                .sum();
        montantTotalLabel.setText(String.format("%.2f €", unpaidTotal));

        // Count only unpaid invoices for the display
        long unpaidCount = invoices.stream()
                .filter(f -> !f.isEstPayer())
                .count();
        nombreFacturesLabel.setText(String.valueOf(unpaidCount));
    }

    /**
     * Sets the controller for the view to interact with the model.
     * This method is typically called by the application's main class.
     * @param factureController The controller that will handle user input and update the model
     */
    public void setController(FactureController factureController) {
        this.factureController = factureController;
    }
}
