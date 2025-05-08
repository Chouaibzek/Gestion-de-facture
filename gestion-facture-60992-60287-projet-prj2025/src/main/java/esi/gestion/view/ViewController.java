<<<<<<< HEAD
<<<<<<< HEAD
package esi.gestion.view;

import esi.gestion.controller.FactureController;
import esi.gestion.model.Facture;
import esi.gestion.model.dto.FactureDto;
import esi.gestion.model.dto.FournisseurDto;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

import java.io.File;
import java.util.List;

public class ViewController {
    @FXML
    private Label dropLabel;

    @FXML
    private TextArea resultTextArea;

    private FactureController factureController;


    public void initialize() {
        setupDragAndDrop();
    }

    public void setController(FactureController controller) {
        this.factureController = controller;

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
            // Chercher le premier fichier PDF dans la liste des fichiers déposés
            File pdfFile = db.getFiles().stream()
                    .filter(file -> file.getName().toLowerCase().endsWith(".pdf"))
                    .findFirst()
                    .orElse(null);

            if (pdfFile != null) {
                processFile(pdfFile);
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
            Facture factureAnalysee = factureController.importerFacture(file.getAbsolutePath());

            // Sauvegarder directement dans la base de données sans afficher les détails
            FactureDto factureDto = factureAnalysee.convertirEnFactureDto();
            FournisseurDto fournisseurDto = factureAnalysee.convertirEnFournisseurDto();

            factureController.sauvegarder(factureDto, fournisseurDto);

            System.out.println(factureDto.getMontant());

            // Afficher simplement un message de confirmation
            resultTextArea.setText("Facture sauvegardée avec succès !");

            // Optionnellement, effacer le message après quelques secondes
            new Thread(() -> {
                try {
                    Thread.sleep(3000);
                    // Exécuter sur le thread JavaFX
                    javafx.application.Platform.runLater(() -> {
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
                    javafx.application.Platform.runLater(() -> {
                        resultTextArea.clear();
                    });
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }
}
=======
=======
>>>>>>> Chouaib-60992
package esi.gestion.view;

import esi.gestion.controller.FactureController;
import esi.gestion.model.dto.FactureDto;
import esi.gestion.model.dto.FournisseurDto;
<<<<<<< HEAD
=======

import esi.gestion.model.observer.Observable;
import esi.gestion.model.observer.Observer;
import javafx.application.Platform;
>>>>>>> Chouaib-60992
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

<<<<<<< HEAD
public class ViewController {
=======
public class ViewController implements Observer {
>>>>>>> Chouaib-60992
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

<<<<<<< HEAD
=======
    @Override
    public void update(Observable observable, Object data) {
        // Handle updates from Observable objects
        Platform.runLater(() -> {
            if (data instanceof String) {
                String action = (String) data;
                switch (action) {
                    case "SAVE":
                    case "IMPORT":
                        // Refresh data when a new invoice is saved or imported
                        chargerFactures();
                        chargerFournisseurs();
                        updateMontantTotal();
                        break;
                    case "PAYMENT_STATUS_CHANGE":
                        // Refresh when payment status changes
                        chargerFactures();
                        chargerFournisseurs();
                        updateMontantTotal();
                        break;
                    default:
                        // Generic refresh for other actions
                        chargerFactures();
                        chargerFournisseurs();
                        break;
                }
            }
        });
    }

>>>>>>> Chouaib-60992
    private void setupTableColumns() {
        // Configuration des colonnes pour la table des fournisseurs
        colFournisseur.setCellValueFactory(new PropertyValueFactory<>("fournisseur"));

        // Personnaliser la colonne "Du" pour afficher le montant au lieu de la date si estPayer est false
        colId.setCellFactory(column -> {
            return new TableCell<FournisseurDto, Date>() {
                private SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

                @Override
                protected void updateItem(Date item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setText(null);
                    } else {
                        FournisseurDto fournisseur = getTableView().getItems().get(getIndex());
                        if (fournisseur.isEstPayer()) {
                            // Si la facture est payée, afficher la date
                            setText(format.format(item));
                        } else {
                            // Si la facture n'est pas payée, afficher le montant total
                            double montantTotal = factureController.calculerMontantFournisseur(
                                    fournisseur.getFournisseur(), false);
                            setText(String.format("%.2f €", montantTotal));
                        }
                    }
                }
            };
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

        // Configurer la sélection dans la table des fournisseurs pour afficher les factures correspondantes
        factureTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                // Filtrer les factures par fournisseur
                filtrerFacturesParFournisseur(newSelection.getFournisseur());

                // Mettre à jour le montant total
                updateMontantTotal(newSelection.getFournisseur());
            }
        });
    }

    private void filtrerFacturesParFournisseur(String fournisseur) {
        List<FactureDto> factures = factureController.rechercherFacturesParFournisseur(fournisseur);
        ObservableList<FactureDto> facturesObservable = FXCollections.observableArrayList(factures);
        produitTable.setItems(facturesObservable);
    }

    private void updateMontantTotal(String fournisseur) {
        double montantTotal = factureController.calculerMontantFournisseur(fournisseur, false);
        montantTotalLabel.setText(String.format("%.2f €", montantTotal));
    }

    private void setupEventHandlers() {
        // Configurer le bouton de recherche
        searchButton.setOnAction(event -> {
            String critere = searchField.getText();
            if (critere != null && !critere.isEmpty()) {
                List<FournisseurDto> resultats = factureController.rechercherFournisseurs(critere);
                factureTable.setItems(FXCollections.observableArrayList(resultats));
            } else {
                chargerFournisseurs();
            }
        });

        // Configurer la case à cocher pour les factures impayées
        checkImpayees.setOnAction(event -> {
            boolean montrerImpayees = checkImpayees.isSelected();
            List<FournisseurDto> fournisseurs = factureController.getFournisseursByPayement(!montrerImpayees);
            factureTable.setItems(FXCollections.observableArrayList(fournisseurs));

            List<FactureDto> factures = factureController.getFacturesByPayement(!montrerImpayees);
            produitTable.setItems(FXCollections.observableArrayList(factures));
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
            // Chercher le premier fichier PDF dans la liste des fichiers déposés
            File pdfFile = db.getFiles().stream()
                    .filter(file -> file.getName().toLowerCase().endsWith(".pdf"))
                    .findFirst()
                    .orElse(null);

            if (pdfFile != null) {
                processFile(pdfFile);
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

<<<<<<< HEAD
            // Rafraîchir les tableaux après sauvegarde
            chargerFactures();
            chargerFournisseurs();
            updateMontantTotal();
=======
            // Les mises à jour des tables seront gérées par la méthode update() grâce au pattern Observer
>>>>>>> Chouaib-60992

            // Optionnellement, effacer le message après quelques secondes
            new Thread(() -> {
                try {
                    Thread.sleep(3000);
                    // Exécuter sur le thread JavaFX
<<<<<<< HEAD
                    javafx.application.Platform.runLater(() -> {
=======
                    Platform.runLater(() -> {
>>>>>>> Chouaib-60992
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
<<<<<<< HEAD
                    javafx.application.Platform.runLater(() -> {
=======
                    Platform.runLater(() -> {
>>>>>>> Chouaib-60992
                        resultTextArea.clear();
                    });
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }

    // Méthode pour charger les factures depuis la base de données
<<<<<<< HEAD
    private void chargerFactures() {
=======
    public void chargerFactures() {
>>>>>>> Chouaib-60992
        List<FactureDto> factures = factureController.getAllFactures();
        ObservableList<FactureDto> facturesObservable = FXCollections.observableArrayList(factures);
        produitTable.setItems(facturesObservable);
    }

<<<<<<< HEAD
    private void chargerFournisseurs() {
=======
    public void chargerFournisseurs() {
>>>>>>> Chouaib-60992
        List<FournisseurDto> fournisseurs = factureController.getAllFournisseurs();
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
<<<<<<< HEAD
}
>>>>>>> bc94d21e489cd849396dad4f32f6193f81109b2d
=======
}
>>>>>>> Chouaib-60992
