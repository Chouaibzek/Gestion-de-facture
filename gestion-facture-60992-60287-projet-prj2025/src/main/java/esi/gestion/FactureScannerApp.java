<<<<<<< HEAD
<<<<<<< HEAD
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
    @Override
    public void start(Stage primaryStage) throws IOException {
        // Chargement du fichier FXML existant
        FXMLLoader loader = new FXMLLoader(FactureScannerApp.class.getResource("facture_epure2.fxml"));
        Parent root = loader.load();

        ViewController viewController = loader.getController();


        Facture factureModel = new Facture();

        FactureController factureController = new FactureController(factureModel, viewController);

        viewController.setController(factureController);

        // Configuration de la scène
        Scene scene = new Scene(root);
        primaryStage.setTitle("Scanner de Factures");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
=======
=======
>>>>>>> Chouaib-60992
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
    @Override
    public void start(Stage primaryStage) throws IOException {
        // Chargement du fichier FXML existant
        FXMLLoader loader = new FXMLLoader(FactureScannerApp.class.getResource("facture_epure2.fxml"));
        Parent root = loader.load();

        ViewController viewController = loader.getController();


        Facture factureModel = new Facture();

        FactureController factureController = new FactureController(factureModel, viewController);

        viewController.setController(factureController);
        viewController.init();

        // Configuration de la scène
        Scene scene = new Scene(root);
        primaryStage.setTitle("Scanner de Factures");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
<<<<<<< HEAD
>>>>>>> bc94d21e489cd849396dad4f32f6193f81109b2d
=======
>>>>>>> Chouaib-60992
