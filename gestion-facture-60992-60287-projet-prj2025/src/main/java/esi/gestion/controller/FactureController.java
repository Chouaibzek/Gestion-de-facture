package esi.gestion.controller;

import esi.gestion.model.Facture;
import esi.gestion.model.dto.FactureDto;
import esi.gestion.model.dto.FournisseurDto;
import esi.gestion.view.ViewController;
import net.sourceforge.tess4j.TesseractException;

import java.io.IOException;
import java.util.List;

public class FactureController {
    private List<FactureDto> factures;
    private List<FournisseurDto> fournisseurs;
    private Facture factureModel;
    private ViewController view;

    public FactureController(Facture factureModel, ViewController view) {
        this.factureModel = factureModel;
        this.view = view;
    }

    public Facture importerFacture(String path) throws TesseractException, IOException {
        return factureModel.importerFacture(path);
    }

    public void sauvegarder(FactureDto factureDto, FournisseurDto fournisseurDto){
        factureModel.sauvegarder(factureDto, fournisseurDto);
    }

}
