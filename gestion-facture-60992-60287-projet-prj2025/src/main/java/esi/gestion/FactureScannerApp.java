package esi.gestion;

import esi.gestion.controller.FactureController;
import esi.gestion.model.Facture;
import esi.gestion.view.ViewController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class FactureScannerApp extends Application {

    private FactureController factureController;

    @Override
    public void start(Stage primaryStage) throws IOException {
        // Chargement du fichier FXML existant
        FXMLLoader loader = new FXMLLoader(FactureScannerApp.class.getResource("facture_epure2.fxml"));
        Parent root = loader.load();

        ViewController viewController = loader.getController();


        Facture factureModel = new Facture();

        factureController = new FactureController(factureModel, viewController);

        viewController.setController(factureController);
        viewController.init();

        // Configuration de la scène
        Scene scene = new Scene(root);
        primaryStage.setTitle("Scanner de Factures");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        // Méthode appelée lors de la fermeture de l'application
        if (factureController != null) {
            factureController.arreterThreads();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
