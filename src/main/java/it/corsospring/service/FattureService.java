package it.corsospring.service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.corsospring.chiaviComposte.FattureId;
import it.corsospring.entità.DettaglioOrdine;
import it.corsospring.entità.Fatture;
import it.corsospring.entità.Ordine;
import it.corsospring.repository.DettaglioOrdineRepository;
import it.corsospring.repository.FattureRepository;
import it.corsospring.repository.OrdineRepository;

@Service
public class FattureService {

    @Autowired
    private FattureRepository fattureRepository;

    @Autowired
    private OrdineRepository ordineRepository;

    @Autowired
    private DettaglioOrdineRepository dettaglioOrdineRepository;

    @Autowired
    private GeneratorePDF generatorePDF;

    @Transactional
    public byte[] generaORecuperaFattura(Integer codiceOrdine) {

        // 1. Recupera l'ordine
        Ordine ordine = ordineRepository.findById(codiceOrdine).orElse(null);

        if (ordine == null) {
            throw new NoSuchElementException("Ordine non trovato");
        }

        // 2. Controlla se l'ordine è già fatturato
        if (ordine.isFattura()) {

            Fatture fatturaEsistente = fattureRepository
                    .findByOrdine_CodiceOrdine(codiceOrdine).orElse(null);

            if (fatturaEsistente == null) {
                throw new NoSuchElementException(
                        "Fattura non trovata per l'ordine indicato");
            }

            return fatturaEsistente.getFile();
        }

        // 3. Recupera i dettagli dell'ordine
        List<DettaglioOrdine> dettagli =
                dettaglioOrdineRepository.findByOrdine_CodiceOrdine(codiceOrdine);

        if (dettagli.isEmpty()) {
            throw new IllegalArgumentException("L'ordine non contiene prodotti");
        }

        // 4. Determina anno e progressivo
        Integer anno = LocalDate.now().getYear();

        Integer progressivo = fattureRepository.prossimoProgressivo(anno);

        // 5. Genera il PDF
        byte[] pdf = generatorePDF.generaPDF(
                ordine, dettagli, anno, progressivo);

        // 6. Crea la fattura
        Fatture fattura = new Fatture();

        FattureId id = new FattureId(anno, progressivo);

        fattura.setId(id);
        fattura.setDataFattura(LocalDate.now());
        fattura.setOrdine(ordine);
        fattura.setFile(pdf);

        // 7. Salva la fattura
        fattureRepository.save(fattura);

        // 8. Aggiorna lo stato dell'ordine
        ordine.setFattura(true);

        return pdf;
    }
}
