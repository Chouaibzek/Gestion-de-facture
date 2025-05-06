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