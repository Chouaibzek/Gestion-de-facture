module esi.gestion {
    requires javafx.controls;
    requires javafx.fxml;


    opens esi.gestion to javafx.fxml;
    exports esi.gestion;
}