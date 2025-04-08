module be.esi.prj.gestionfactureprojetprj20256099260287 {
    requires javafx.controls;
    requires javafx.fxml;


    opens be.esi.prj.gestionfactureprojetprj20256099260287 to javafx.fxml;
    exports be.esi.prj.gestionfactureprojetprj20256099260287;
    exports modele;
    opens modele to javafx.fxml;
}