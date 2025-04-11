module esi.gestion {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires org.apache.pdfbox;
    requires tess4j;


    opens esi.gestion to javafx.fxml;
    exports esi.gestion;
}