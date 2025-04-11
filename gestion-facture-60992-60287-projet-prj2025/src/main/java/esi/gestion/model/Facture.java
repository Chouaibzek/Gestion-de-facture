package esi.gestion.model;

import esi.gestion.model.dto.FactureDto;
import esi.gestion.model.repository.DatabaseRepository;
import net.sourceforge.tess4j.TesseractException;

import java.io.IOException;

public class Facture {

    private FactureScanner scanner;
    private DatabaseRepository repository;

    public void sauvegarder(FactureDto factureDto) {
        repository.sauvegarder(factureDto);

    }

    public void importerFacture(String path) throws TesseractException, IOException {
        scanner.scanFacture(path);
    }
}
