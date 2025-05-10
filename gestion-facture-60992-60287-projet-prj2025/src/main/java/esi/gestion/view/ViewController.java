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
import java.util.Date;
import java.util.List;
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
    private TableColumn<FournisseurDto, Date> colId;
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
    private TextField searchField;
    @FXML
    private Button searchButton;
    @FXML
    private CheckBox checkImpayees;

    private FactureController factureController;

    public void initialize() {
        setupDragAndDrop();
        setupTableColumns();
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
                    // Une facture a été importée avec succès
                    String path = message.substring(15);
                    String fileName = new File(path).getName();
                    resultTextArea.appendText("Facture " + fileName + " importée avec succès\n");
                    // Rafraîchir les données
                    chargerFactures();
                    chargerFournisseurs();
                    updateMontantTotal();
                }
                else if (message.startsWith("IMPORT_ERROR:")) {
                    // Une erreur s'est produite lors de l'importation
                    String[] parts = message.substring(13).split(":", 2);
                    String path = parts[0];
                    String error = parts.length > 1 ? parts[1] : "Erreur inconnue";
                    String fileName = new File(path).getName();
                    resultTextArea.appendText("Erreur lors de l'importation de " + fileName + ": " + error + "\n");
                }
                else {
                    // Traitement des autres types de notifications (comme dans votre code existant)
                    switch (message) {
                        case "SAVE":
                        case "IMPORT":
                        case "PAYMENT_STATUS_CHANGE":
                            chargerFactures();
                            chargerFournisseurs();
                            updateMontantTotal();
                            break;
                        default:
                            chargerFactures();
                            chargerFournisseurs();
                            break;
                    }
                }
            }
        });
    }

    private void setupTableColumns() {
        // Configuration des colonnes pour la table des fournisseurs
        colFournisseur.setCellValueFactory(new PropertyValueFactory<>("fournisseur"));

        // Configure the "from" column (colId) to show the total amount of all invoices for each supplier
        colId.setCellFactory(column -> {
            return new TableCell<FournisseurDto, Date>() {
                @Override
                protected void updateItem(Date item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setText(null);
                    } else {
                        FournisseurDto fournisseur = getTableView().getItems().get(getIndex());
                        // Calculate the total amount for this supplier using supplier ID
                        double totalAmount = factureController.calculateTotalAmountForSupplier(fournisseur.getId());
                        setText(String.format("%.2f €", totalAmount));
                    }
                }
            };
        });

        // Handle supplier click event to show all related invoices
        factureTable.setRowFactory(tv -> {
            TableRow<FournisseurDto> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 1) {
                    FournisseurDto selectedSupplier = row.getItem();
                    System.out.println("Selected supplier: " + selectedSupplier.getFournisseur() + " (ID: " + selectedSupplier.getId() + ")");
                    // Filter invoices by supplier ID
                    filtrerFacturesParFournisseurId(selectedSupplier.getId());
                    // Update total amount
                    updateMontantTotal(selectedSupplier.getId());
                }
            });
            return row;
        });

        colAdresse.setCellValueFactory(new PropertyValueFactory<>("address"));
        colAdresse.setCellFactory(column -> new TableCell<FournisseurDto, String>() {
            @Override
            protected void updateItem(String address, boolean empty) {
                super.updateItem(address, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(address == null || address.trim().isEmpty() ?
                            "Adresse non spécifiée" : address.trim());
                    // Appliquer un style différent pour les adresses non spécifiées
                    if (address == null || address.trim().isEmpty()) {
                        setStyle("-fx-text-fill: #999999; -fx-font-style: italic;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });

        colTVA.setCellValueFactory(new PropertyValueFactory<>("estPayer"));

        // Configuration des colonnes pour la table des factures
        colProduitNom.setCellValueFactory(new PropertyValueFactory<>("id"));

        // Formater la date sans l'heure dans le tableau des factures
        colProduitPrix.setCellFactory(column -> {
            return new TableCell<FactureDto, Date>() {
                private SimpleDateFormat format = new SimpleDateFormat("EEE MMM dd yyyy");
                @Override
                protected void updateItem(Date item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(format.format(item));
                    }
                }
            };
        });

        colProduitPrix.setCellValueFactory(new PropertyValueFactory<>("date"));
        colProduitQuantite.setCellValueFactory(new PropertyValueFactory<>("montant"));
        colTva.setCellValueFactory(new PropertyValueFactory<>("tva"));
        colEstPaye.setCellValueFactory(new PropertyValueFactory<>("estPayer"));
    }

    // Ensure this method gets all invoices for a supplier by ID
    private void filtrerFacturesParFournisseurId(int fournisseurId) {
        System.out.println("Filtering invoices for supplier ID: " + fournisseurId);
        List<FactureDto> factures = factureController.getFacturesForFournisseur(fournisseurId);
        System.out.println("Found " + factures.size() + " invoice(s) for this supplier");
        ObservableList<FactureDto> facturesObservable = FXCollections.observableArrayList(factures);
        produitTable.setItems(facturesObservable);
    }

    // Update the total amount display based on supplier ID
    private void updateMontantTotal(int supplierId) {
        double montantTotal = factureController.calculateTotalAmountForSupplier(supplierId);
        montantTotalLabel.setText(String.format("%.2f €", montantTotal));
    }

    // Legacy method - now calls the ID version
    private void updateMontantTotal(String fournisseur) {
        // Find the supplier ID for this fournisseur name (if possible)
        // Otherwise fallback to the old calculation
        List<FournisseurDto> fournisseurs = factureController.getUniqueFournisseurs(false);
        for (FournisseurDto f : fournisseurs) {
            if (f.getFournisseur().equals(fournisseur)) {
                // Found the supplier, use the ID-based method
                updateMontantTotal(f.getId());
                return;
            }
        }
        // Fallback to old calculation if supplier ID not found
        double montantTotal = factureController.calculerMontantFournisseur(fournisseur, false);
        montantTotalLabel.setText(String.format("%.2f €", montantTotal));
    }

    private void setupEventHandlers() {
        // Configurer le bouton de recherche
        searchButton.setOnAction(event -> {
            String critere = searchField.getText();
            if (critere != null && !critere.isEmpty()) {
                try {
                    // Essayer de parser la date (format attendu: dd/MM/yyyy)
                    SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
                    Date date = format.parse(critere);
                    // Si c'est une date valide, rechercher par date
                    List<FournisseurDto> resultatsFournisseurs = factureController.rechercherFournisseursByDate(date);
                    // Éviter les doublons en utilisant un Set avec l'ID comme critère
                    List<FournisseurDto> fournisseursUniques = resultatsFournisseurs.stream()
                            .distinct()
                            .collect(Collectors.toList());
                    factureTable.setItems(FXCollections.observableArrayList(fournisseursUniques));
                    // Effacer les factures précédentes
                    produitTable.getItems().clear();
                    // Pour le premier fournisseur trouvé, afficher ses factures
                    if (!fournisseursUniques.isEmpty()) {
                        FournisseurDto premierFournisseur = fournisseursUniques.get(0);
                        List<FactureDto> facturesDuFournisseur = factureController.getFacturesForFournisseur(premierFournisseur.getId());
                        // Éviter les doublons de factures
                        List<FactureDto> facturesUniques = facturesDuFournisseur.stream()
                                .distinct()
                                .collect(Collectors.toList());
                        produitTable.setItems(FXCollections.observableArrayList(facturesUniques));
                        // Mettre à jour le montant total pour ce fournisseur
                        updateMontantTotal(premierFournisseur.getId());
                    }
                } catch (ParseException e) {
                    // Si ce n'est pas une date valide, rechercher par nom de fournisseur
                    List<FournisseurDto> resultatsFournisseurs = factureController.rechercherFournisseurs(critere);
                    // Éviter les doublons
                    List<FournisseurDto> fournisseursUniques = resultatsFournisseurs.stream()
                            .distinct()
                            .collect(Collectors.toList());
                    factureTable.setItems(FXCollections.observableArrayList(fournisseursUniques));
                    // Effacer les factures précédentes
                    produitTable.getItems().clear();
                    // Pour le premier fournisseur trouvé, afficher ses factures
                    if (!fournisseursUniques.isEmpty()) {
                        FournisseurDto premierFournisseur = fournisseursUniques.get(0);
                        List<FactureDto> facturesDuFournisseur = factureController.getFacturesForFournisseur(premierFournisseur.getId());
                        // Éviter les doublons de factures
                        List<FactureDto> facturesUniques = facturesDuFournisseur.stream()
                                .distinct()
                                .collect(Collectors.toList());
                        produitTable.setItems(FXCollections.observableArrayList(facturesUniques));
                        // Mettre à jour le montant total pour ce fournisseur
                        updateMontantTotal(premierFournisseur.getId());
                    }
                }
            } else {
                // Si le champ de recherche est vide, réinitialiser l'affichage
                chargerFournisseurs();
                chargerFactures();
            }
        });

        // Configuration du checkImpayees...
        checkImpayees.setOnAction(event -> {
            boolean montrerImpayees = checkImpayees.isSelected();
            List<FournisseurDto> fournisseurs = factureController.getUniqueFournisseurs(!montrerImpayees);
            factureTable.setItems(FXCollections.observableArrayList(fournisseurs));
            List<FactureDto> factures = factureController.getFacturesByPayement(!montrerImpayees);
            // Éviter les doublons de factures
            List<FactureDto> facturesUniques = factures.stream()
                    .distinct()
                    .collect(Collectors.toList());
            produitTable.setItems(FXCollections.observableArrayList(facturesUniques));
        });
    }

    private void setupDragAndDrop() {
        // Configurer les événements de drag and drop sur le label
        dropLabel.setOnDragOver(this::handleDragOver);
        dropLabel.setOnDragDropped(this::handleDragDropped);
        dropLabel.setOnDragEntered(event -> {
            // Changer l'apparence lorsqu'un fichier est survolé
            dropLabel.setStyle("-fx-border-color: #4d90fe; -fx-border-style: dashed; -fx-border-width: 2px; -fx-background-color: #e8f0fe;");
        });
        dropLabel.setOnDragExited(event -> {
            // Restaurer l'apparence normale
            dropLabel.setStyle("-fx-border-color: #cccccc; -fx-border-style: dashed; -fx-border-width: 2px;");
        });
    }

    private void handleDragOver(DragEvent event) {
        // Accepter uniquement les fichiers
        if (event.getDragboard().hasFiles()) {
            List<File> files = event.getDragboard().getFiles();
            // Vérifier si au moins un fichier PDF est présent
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
            // Filtrer pour ne garder que les fichiers PDF
            List<String> pdfFiles = db.getFiles().stream()
                    .filter(file -> file.getName().toLowerCase().endsWith(".pdf"))
                    .map(File::getAbsolutePath)
                    .collect(Collectors.toList());
            if (!pdfFiles.isEmpty()) {
                // Traiter tous les fichiers PDF en parallèle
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
            // Afficher uniquement un message simple indiquant que le traitement est en cours
            resultTextArea.setText("Traitement du fichier " + file.getName() + "...");
            // Utiliser le scanner OCR pour analyser le fichier
            FactureDto factureDto = factureController.importerFacture(file.getAbsolutePath());
            // Vérifier si le fournisseur a été correctement extrait
            if (factureDto == null) {
                resultTextArea.setText("Erreur: Impossible de traiter la facture.");
                return;
            }

            // Afficher simplement un message de confirmation
            resultTextArea.setText("Facture sauvegardée avec succès !");
            // Les mises à jour des tables seront gérées par la méthode update() grâce au pattern Observer
            // Optionnellement, effacer le message après quelques secondes
            new Thread(() -> {
                try {
                    Thread.sleep(3000);
                    // Exécuter sur le thread JavaFX
                    Platform.runLater(() -> {
                        resultTextArea.clear();
                    });
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        } catch (Exception e) {
            resultTextArea.setText("Erreur : " + e.getMessage());
            // Effacer également le message d'erreur après quelques secondes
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

    // Méthode pour charger les factures depuis la base de données
    public void chargerFactures() {
        List<FactureDto> factures = factureController.getAllFactures();
        ObservableList<FactureDto> facturesObservable = FXCollections.observableArrayList(factures);
        produitTable.setItems(facturesObservable);
    }

    public void chargerFournisseurs() {
        boolean montrerImpayees = checkImpayees != null && checkImpayees.isSelected();
        // Utiliser la nouvelle méthode qui évite les doublons de fournisseurs
        List<FournisseurDto> fournisseurs = factureController.getUniqueFournisseurs(!montrerImpayees);
        ObservableList<FournisseurDto> fournisseursObservable = FXCollections.observableArrayList(fournisseurs);
        factureTable.setItems(fournisseursObservable);
    }

    // Méthode pour mettre à jour le montant total
    private void updateMontantTotal() {
        boolean montrerImpayees = checkImpayees != null && checkImpayees.isSelected();
        double montantTotal = factureController.calculerMontantTotal(!montrerImpayees);
        montantTotalLabel.setText(String.format("%.2f €", montantTotal));
    }

    public void setController(FactureController factureController) {
        this.factureController = factureController;
    }
}
