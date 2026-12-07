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

import it.corsospring.entità.Sconti;
import it.corsospring.response.ScontiResponse;
import it.corsospring.service.ScontiService;

@RestController
@RequestMapping("/sconti")
public class ScontiController {

    private static final Logger logger = LoggerFactory.getLogger(ScontiController.class);

    @Autowired
    private ScontiService scontiService;

    @PostMapping("/add")
    public ScontiResponse salva(@RequestBody Sconti sconto) {

        ScontiResponse response = new ScontiResponse();

        logger.info("Richiesta REST per salvare uno sconto");

        response.setMessaggio(scontiService.validaSconto(sconto));

        if (StringUtils.isEmpty(response.getMessaggio())) {

            Sconti salvato = scontiService.salva(sconto);

            response.setSconto(salvato);

        } else {

            response.setEsitoPositivo(false);
        }

        logger.info("Richiesta salvataggio sconto completata");

        return response;
    }

    @PutMapping("/update/{id}")
    public ScontiResponse aggiorna(@PathVariable int id, @RequestBody Sconti sconto) {

        ScontiResponse response = new ScontiResponse();

        logger.info("Richiesta REST per aggiornare sconto ID: {}", id);

        sconto.setCodiceSconto(id);

        response.setMessaggio(scontiService.validaId(id));

        if (StringUtils.isEmpty(response.getMessaggio())) {

            response.setMessaggio(scontiService.validaDatiAggiornamento(sconto));
        }

        if (StringUtils.isEmpty(response.getMessaggio())) {

            Sconti aggiornato = scontiService.aggiorna(sconto);

            response.setSconto(aggiornato);

        } else {

            response.setEsitoPositivo(false);
        }

        logger.info("Aggiornamento sconto completato: {}", id);

        return response;
    }

    @GetMapping("/get-sconti")
    public ScontiResponse trovaTutti() {

        ScontiResponse response = new ScontiResponse();

        logger.info("Richiesta REST per visualizzare tutti gli sconti");

        List<Sconti> sconti = scontiService.trovaTutti();

        response.setSconti(sconti);

        logger.info("Restituiti {} sconti", sconti.size());

        return response;
    }

    @GetMapping("/sconto/{id}")
    public ScontiResponse trovaPerId(@PathVariable int id) {

        ScontiResponse response = new ScontiResponse();

        logger.info("Richiesta REST per cercare sconto ID: {}", id);

        Sconti sconto = scontiService.trovaPerId(id);

        if (sconto != null) {

            response.setSconto(sconto);

        } else {

            response.setMessaggio("Sconto non trovato");

            response.setEsitoPositivo(false);
        }

        logger.info("Ricerca sconto completata: {}", id);

        return response;
    }

    @DeleteMapping("/delete/{id}")
    public ScontiResponse elimina(@PathVariable int id) {

        ScontiResponse response = new ScontiResponse();

        logger.info("Richiesta REST per eliminare sconto ID: {}", id);

        response.setMessaggio(scontiService.validaId(id));

        if (StringUtils.isEmpty(response.getMessaggio())) {

            Sconti sconto = scontiService.trovaPerId(id);

            scontiService.elimina(id);

            response.setSconto(sconto);

        } else {

            response.setEsitoPositivo(false);
        }

        logger.info("Eliminazione sconto completata: {}", id);

        return response;
    }
}