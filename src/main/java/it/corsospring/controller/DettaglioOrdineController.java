package it.corsospring.controller;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.corsospring.chiaviComposte.DettaglioOrdineId;
import it.corsospring.entità.DettaglioOrdine;
import it.corsospring.response.DettaglioOrdineResponse;
import it.corsospring.service.DettaglioOrdineService;

@RestController
@RequestMapping("/dettagli-ordine")
public class DettaglioOrdineController {

    private static final Logger logger = LoggerFactory.getLogger(DettaglioOrdineController.class);

    @Autowired
    private DettaglioOrdineService dettaglioOrdineService;

    @PostMapping("/add")
    public DettaglioOrdineResponse salva(@RequestBody DettaglioOrdine dettaglio) {

        DettaglioOrdineResponse response = new DettaglioOrdineResponse();

        logger.info("Richiesta REST per salvare un dettaglio ordine");

        response.setMessaggio(dettaglioOrdineService.validaInserimentoDettaglio(dettaglio));

        if (StringUtils.isEmpty(response.getMessaggio())) {

            DettaglioOrdine salvato = dettaglioOrdineService.salva(dettaglio);

            response.setDettaglioOrdine(salvato);

        } else {

            response.setEsitoPositivo(false);
        }

        logger.info("Richiesta salvataggio dettaglio ordine completata");

        return response;
    }

    @PutMapping("/update/{codiceOrdine}/{progressivo}")
    public DettaglioOrdineResponse aggiorna(
            @PathVariable int codiceOrdine,
            @PathVariable int progressivo,
            @RequestBody DettaglioOrdine dettaglio) {

        DettaglioOrdineResponse response = new DettaglioOrdineResponse();

        logger.info("Richiesta REST per aggiornare dettaglio ordine: ordine {}, progressivo {}",
                codiceOrdine, progressivo);

        DettaglioOrdineId id = new DettaglioOrdineId(codiceOrdine, progressivo);

        dettaglio.setId(id);

        response.setMessaggio(dettaglioOrdineService.validaId(id));

        if (StringUtils.isEmpty(response.getMessaggio())) {

            response.setMessaggio(dettaglioOrdineService.validaAggiornamentoDettaglio(dettaglio));
        }

        if (StringUtils.isEmpty(response.getMessaggio())) {

            DettaglioOrdine aggiornato = dettaglioOrdineService.aggiorna(dettaglio);

            response.setDettaglioOrdine(aggiornato);

        } else {

            response.setEsitoPositivo(false);
        }

        logger.info("Aggiornamento dettaglio ordine completato: ordine {}, progressivo {}",
                codiceOrdine, progressivo);

        return response;
    }

    @GetMapping("/get-dettagli")
    public DettaglioOrdineResponse trovaTutti() {

        DettaglioOrdineResponse response = new DettaglioOrdineResponse();

        logger.info("Richiesta REST per visualizzare tutti i dettagli ordine");

        List<DettaglioOrdine> dettagli = dettaglioOrdineService.trovaTutti();

        response.setDettagliOrdine(dettagli);

        logger.info("Restituiti {} dettagli ordine", dettagli.size());

        return response;
    }

    @GetMapping("/dettaglio/{codiceOrdine}/{progressivo}")
    public DettaglioOrdineResponse trovaPerId(
            @PathVariable int codiceOrdine,
            @PathVariable int progressivo) {

        DettaglioOrdineResponse response = new DettaglioOrdineResponse();

        logger.info("Richiesta REST per cercare dettaglio ordine: ordine {}, progressivo {}",
                codiceOrdine, progressivo);

        DettaglioOrdineId id = new DettaglioOrdineId(codiceOrdine, progressivo);

        DettaglioOrdine dettaglio = dettaglioOrdineService.trovaPerId(id);

        if (dettaglio != null) {

            response.setDettaglioOrdine(dettaglio);

        } else {

            response.setMessaggio("Dettaglio ordine non trovato");

            response.setEsitoPositivo(false);
        }

        logger.info("Ricerca dettaglio ordine completata: ordine {}, progressivo {}",
                codiceOrdine, progressivo);

        return response;
    }

    @DeleteMapping("/delete/{codiceOrdine}/{progressivo}")
    public DettaglioOrdineResponse elimina(
            @PathVariable int codiceOrdine,
            @PathVariable int progressivo) {

        DettaglioOrdineResponse response = new DettaglioOrdineResponse();

        logger.info("Richiesta REST per eliminare dettaglio ordine: ordine {}, progressivo {}",
                codiceOrdine, progressivo);

        DettaglioOrdineId id = new DettaglioOrdineId(codiceOrdine, progressivo);

        response.setMessaggio(dettaglioOrdineService.validaId(id));

        if (StringUtils.isEmpty(response.getMessaggio())) {

            DettaglioOrdine dettaglio = dettaglioOrdineService.trovaPerId(id);

            dettaglioOrdineService.elimina(id);

            response.setDettaglioOrdine(dettaglio);

        } else {

            response.setEsitoPositivo(false);
        }

        logger.info("Eliminazione dettaglio ordine completata: ordine {}, progressivo {}",
                codiceOrdine, progressivo);

        return response;
    }
}
