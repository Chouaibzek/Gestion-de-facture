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

/**
 * Main application class for the Invoice Scanner application.
 * This class initializes the JavaFX application, loads the FXML view,
 * and sets up the MVC components (Model, View, Controller).
 */
public class FactureScannerApp extends Application {

    private FactureController factureController;

    /**
     * Starts the JavaFX application.
     * Loads the FXML view, initializes the MVC components, and configures the primary stage.
     * 
     * @param primaryStage The primary stage for this application
     * @throws IOException If there is an error loading the FXML file
     */
    @Override
    public void start(Stage primaryStage) throws IOException {
        // Load the existing FXML file
        FXMLLoader loader = new FXMLLoader(FactureScannerApp.class.getResource("facture_epure2.fxml"));
        Parent root = loader.load();

        ViewController viewController = loader.getController();

        Facture factureModel = new Facture();

        factureController = new FactureController(factureModel, viewController);

        viewController.setController(factureController);
        viewController.init();

        // Configure the scene
        Scene scene = new Scene(root);
        primaryStage.setTitle("Scanner de Factures");
        primaryStage.setScene(scene);

        // Adjust the window to the user's screen
        primaryStage.setMaximized(true);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);

        primaryStage.show();
    }

    /**
     * Called when the application is stopping.
     * Ensures that all threads are properly stopped before the application closes.
     */
    @Override
    public void stop() {
        // Method called when the application is closing
        if (factureController != null) {
            factureController.arreterThreads();
        }
    }

    /**
     * The main entry point for the application.
     * 
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
