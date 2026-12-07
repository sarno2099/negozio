package it.corsospring.controller;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.corsospring.entità.PrezziProdotto;
import it.corsospring.service.PrezziProdottoService;

@RestController
@RequestMapping("/prezzi-prodotti")
public class PrezziProdottoController {

    private static final Logger logger =
            LoggerFactory.getLogger(PrezziProdottoController.class);

    @Autowired
    private PrezziProdottoService prezziProdottoService;

    @PostMapping("/add")
    public PrezziProdotto salva(@RequestBody PrezziProdotto prezziProdotto) {

        logger.info("Richiesta REST per salvare un prezzo prodotto");

        PrezziProdotto salvato = prezziProdottoService.salva(prezziProdotto);

        logger.info("Richiesta salvataggio prezzo prodotto completata");

        return salvato;
    }

    @PutMapping("/update/{codiceProdotto}/{dataInizio}/{dataFine}")
    public PrezziProdotto aggiorna(
            @PathVariable int codiceProdotto,
            @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate dataInizio,
            @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate dataFine,
            @RequestBody PrezziProdotto prezziProdotto) {

        logger.info("Richiesta REST per aggiornare prezzo prodotto: {}", codiceProdotto);

        PrezziProdottoId id = new PrezziProdottoId(
                codiceProdotto, dataInizio, dataFine);

        prezziProdotto.setId(id);

        PrezziProdotto aggiornato = prezziProdottoService.aggiorna(prezziProdotto);

        logger.info("Aggiornamento prezzo prodotto completato: {}", codiceProdotto);

        return aggiornato;
    }

    @GetMapping("/get-prezzi")
    public List<PrezziProdotto> trovaTutti() {

        logger.info("Richiesta REST per visualizzare tutti i prezzi prodotto");

        List<PrezziProdotto> prezzi = prezziProdottoService.trovaTutti();

        logger.info("Restituiti {} prezzi prodotto", prezzi.size());

        return prezzi;
    }

    @GetMapping("/prezzo/{codiceProdotto}/{dataInizio}/{dataFine}")
    public PrezziProdotto trovaPerId(
            @PathVariable int codiceProdotto,
            @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate dataInizio,
            @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate dataFine) {

        logger.info("Richiesta REST per cercare prezzo prodotto: {}", codiceProdotto);

        PrezziProdotto prezzo = prezziProdottoService.trovaPerId(
                codiceProdotto, dataInizio, dataFine);

        logger.info("Prezzo prodotto trovato: {}", codiceProdotto);

        return prezzo;
    }

    @DeleteMapping("/delete/{codiceProdotto}/{dataInizio}/{dataFine}")
    public void elimina(
            @PathVariable int codiceProdotto,
            @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate dataInizio,
            @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate dataFine) {

        logger.info("Richiesta REST per eliminare prezzo prodotto: {}", codiceProdotto);

        prezziProdottoService.elimina(codiceProdotto, dataInizio, dataFine);

        logger.info("Eliminazione prezzo prodotto completata: {}", codiceProdotto);
    }
}
