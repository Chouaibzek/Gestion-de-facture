module esi.gestion {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires org.apache.pdfbox;
    requires tess4j;

    opens esi.gestion to javafx.fxml;
    exports esi.gestion;

    // Pour le package view
    exports esi.gestion.view to javafx.fxml;
    opens esi.gestion.view to javafx.fxml;

    // Ouvrir les packages DTO pour PropertyValueFactory
    opens esi.gestion.model.dto to javafx.base;

    // Si vous utilisez des contrôleurs dans d'autres packages
    exports esi.gestion.controller to javafx.fxml;
    opens esi.gestion.controller to javafx.fxml;
}