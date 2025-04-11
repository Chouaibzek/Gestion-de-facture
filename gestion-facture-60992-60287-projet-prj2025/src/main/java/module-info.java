module esi.gestion {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens esi.gestion to javafx.fxml;
    exports esi.gestion;
}