package esi.gestion.view;

import esi.gestion.model.Facture;
import esi.gestion.model.FactureScanner;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

import java.io.File;
import java.util.List;

public class viewController {
    @FXML
    private Label dropLabel;

    @FXML
    private TextArea resultTextArea;

    private FactureScanner scanner;

    public void initialize() {
        scanner = new FactureScanner();
        setupDragAndDrop();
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
            resultTextArea.setText("Analyse en cours de " + file.getName() + "...");

            // Utiliser le scanner OCR pour analyser le fichier
            Facture facture = scanner.scanFacture(file.getAbsolutePath());

            // Afficher les résultats dans la zone de texte
            resultTextArea.setText(facture.toString());

        } catch (Exception e) {
            resultTextArea.setText("Erreur lors de l'analyse du fichier : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
