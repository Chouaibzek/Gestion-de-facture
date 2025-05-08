<<<<<<< HEAD
<<<<<<< HEAD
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
=======
=======
>>>>>>> Chouaib-60992
package esi.gestion.controller;

import esi.gestion.model.Facture;
import esi.gestion.model.dto.FactureDto;
import esi.gestion.model.dto.FournisseurDto;
import esi.gestion.view.ViewController;
import net.sourceforge.tess4j.TesseractException;

import java.io.IOException;
import java.util.Date;
import java.util.List;

public class FactureController {
    private Facture factureModel;
    private ViewController view;

    public FactureController(Facture factureModel, ViewController view) {
        this.factureModel = factureModel;
        this.view = view;
<<<<<<< HEAD
=======

        this.factureModel.addObserver(view);
>>>>>>> Chouaib-60992
    }

    public FactureDto importerFacture(String path) throws TesseractException, IOException {
        return factureModel.importerFacture(path);
    }

    public void sauvegarderFacture(FactureDto factureDto, FournisseurDto fournisseurDto) {
        factureModel.sauvegarder(factureDto, fournisseurDto);
    }

    public List<FactureDto> getAllFactures() {
        return factureModel.getAllFactures();
    }

    public List<FournisseurDto> getAllFournisseurs() {
        return factureModel.getAllFournisseurs();
    }

    public List<FactureDto> getFacturesByPayement(boolean estPaye) {
        return factureModel.getFacturesByPayement(estPaye);
    }

    public List<FournisseurDto> getFournisseursByPayement(boolean estPaye) {
        return factureModel.getFournisseursByPayement(estPaye);
    }

    public List<FournisseurDto> rechercherFournisseurs(String critere) {
        return factureModel.rechercherFournisseurs(critere);
    }

    public List<FournisseurDto> rechercherFournisseursByDate(Date date) {
        return factureModel.rechercherFournisseursByDate(date);
    }

    public FournisseurDto rechercherFournisseur(int id) {
        return factureModel.rechercherFournisseur(id);
    }

    public FactureDto rechercherFacture(int id) {
        return factureModel.rechercherFacture(id);
    }

    public List<FactureDto> rechercherFacturesParFournisseur(String fournisseur) {
        return factureModel.rechercherFacturesParFournisseur(fournisseur);
    }

    public double calculerMontantTotal(boolean estPaye) {
        return factureModel.calculerMontantTotal(estPaye);
    }

    public double calculerMontantFournisseur(String fournisseur, boolean estPaye) {
        return factureModel.calculerMontantFournisseur(fournisseur, estPaye);
    }
}
<<<<<<< HEAD
>>>>>>> bc94d21e489cd849396dad4f32f6193f81109b2d
=======
>>>>>>> Chouaib-60992
