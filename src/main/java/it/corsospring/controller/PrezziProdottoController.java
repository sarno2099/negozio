
package it.corsospring.controller;

import java.time.LocalDate;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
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

import it.corsospring.chiaviComposte.PrezziProdottoId;
import it.corsospring.entità.PrezziProdotto;
import it.corsospring.response.PrezziProdottoResponse;
import it.corsospring.service.PrezziProdottoService;

@RestController
@RequestMapping("/prezzi-prodotti")
public class PrezziProdottoController {

    private static final Logger logger = LoggerFactory.getLogger(PrezziProdottoController.class);

    @Autowired
    private PrezziProdottoService prezziProdottoService;

    @PostMapping("/add")
    public PrezziProdottoResponse salva(@RequestBody PrezziProdotto prezziProdotto) {

        PrezziProdottoResponse response = new PrezziProdottoResponse();
        logger.info("Richiesta REST per salvare prezzo prodotto");

        String messaggio = prezziProdottoService.validaInserimentoPrezzo(prezziProdotto);

        if (StringUtils.isEmpty(messaggio)) {
            messaggio = prezziProdottoService.verificaDate(prezziProdotto);
        }

        if (StringUtils.isEmpty(messaggio)) {
            PrezziProdotto salvato = prezziProdottoService.salva(prezziProdotto);
            response.setPrezziProdotto(salvato);
            logger.info("Salvataggio prezzo prodotto completato");
        } else {
            response.setMessaggio(messaggio);
            response.setEsitoPositivo(false);
        }

        return response;
    }

    @PutMapping("/update/{codiceProdotto}/{dataInizio}/{dataFine}")
    public PrezziProdottoResponse aggiorna(
            @PathVariable int codiceProdotto,
            @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate dataInizio,
            @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate dataFine,
            @RequestBody PrezziProdotto prezziProdotto) {

        PrezziProdottoResponse response = new PrezziProdottoResponse();
        logger.info("Richiesta REST per aggiornare prezzo prodotto: {}", codiceProdotto);

        PrezziProdottoId id = new PrezziProdottoId(codiceProdotto, dataInizio, dataFine);
        prezziProdotto.setId(id);

        String messaggio = prezziProdottoService.validaInserimentoPrezzo(prezziProdotto);

        if (StringUtils.isEmpty(messaggio)) {
            messaggio = prezziProdottoService.verificaDate(prezziProdotto);
        }

        if (StringUtils.isEmpty(messaggio)) {
            PrezziProdotto aggiornato = prezziProdottoService.aggiorna(prezziProdotto);
            response.setPrezziProdotto(aggiornato);
            logger.info("Aggiornamento prezzo prodotto completato: {}", codiceProdotto);
        } else {
            response.setMessaggio(messaggio);
            response.setEsitoPositivo(false);
        }

        return response;
    }

    @GetMapping("/get-prezzi")
    public PrezziProdottoResponse trovaTutti() {

        PrezziProdottoResponse response = new PrezziProdottoResponse();
        logger.info("Richiesta REST per visualizzare tutti i prezzi prodotto");

        List<PrezziProdotto> prezzi = prezziProdottoService.trovaTutti();
        response.setPrezziProdottoList(prezzi);

        logger.info("Restituiti {} prezzi prodotto", prezzi.size());

        return response;
    }

    @GetMapping("/prezzo/{codiceProdotto}/{dataInizio}/{dataFine}")
    public PrezziProdottoResponse trovaPerId(
            @PathVariable int codiceProdotto,
            @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate dataInizio,
            @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate dataFine) {

        PrezziProdottoResponse response = new PrezziProdottoResponse();
        logger.info("Richiesta REST per cercare prezzo prodotto: {}", codiceProdotto);

        PrezziProdotto prezzo = prezziProdottoService.trovaPerId(
                codiceProdotto, dataInizio, dataFine);

        response.setPrezziProdotto(prezzo);

        logger.info("Prezzo prodotto trovato: {}", codiceProdotto);

        return response;
    }

    @DeleteMapping("/delete/{codiceProdotto}/{dataInizio}/{dataFine}")
    public PrezziProdottoResponse elimina(
            @PathVariable int codiceProdotto,
            @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate dataInizio,
            @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate dataFine) {

        PrezziProdottoResponse response = new PrezziProdottoResponse();
        logger.info("Richiesta REST per eliminare prezzo prodotto: {}", codiceProdotto);

        PrezziProdotto prezzo = prezziProdottoService.trovaPerId(
                codiceProdotto, dataInizio, dataFine);

        prezziProdottoService.elimina(codiceProdotto, dataInizio, dataFine);
        response.setPrezziProdotto(prezzo);

        logger.info("Eliminazione prezzo prodotto completata: {}", codiceProdotto);

        return response;
    }
}
