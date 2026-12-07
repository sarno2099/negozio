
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

import it.corsospring.entità.Reparto;
import it.corsospring.response.RepartoResponse;
import it.corsospring.service.RepartoService;

@RestController
@RequestMapping("/reparti")
public class RepartoController {

    private static final Logger logger = LoggerFactory.getLogger(RepartoController.class);

    @Autowired
    private RepartoService repartoService;

    @PostMapping("/add")
    public RepartoResponse salva(@RequestBody Reparto reparto) {
        RepartoResponse response = new RepartoResponse();
        logger.info("Richiesta REST per salvare un reparto");

        response.setMessaggio(repartoService.validaDescrizione(reparto));

        if (StringUtils.isEmpty(response.getMessaggio())) {
            Reparto salvato = repartoService.salva(reparto);
            response.setReparto(salvato);
        } else {
            response.setEsitoPositivo(false);
        }

        logger.info("Richiesta salvataggio reparto completata");
        return response;
    }

    @PutMapping("/update/{id}")
    public RepartoResponse aggiorna(@PathVariable int id, @RequestBody Reparto reparto) {
        RepartoResponse response = new RepartoResponse();
        logger.info("Richiesta REST per aggiornare reparto ID: {}", id);

        reparto.setCodiceReparto(id);
        response.setMessaggio(repartoService.validaId(id));

        if (StringUtils.isEmpty(response.getMessaggio())) {
            response.setMessaggio(repartoService.validaDescrizione(reparto));
        }

        if (StringUtils.isEmpty(response.getMessaggio())) {
            Reparto aggiornato = repartoService.aggiorna(reparto);
            response.setReparto(aggiornato);
        } else {
            response.setEsitoPositivo(false);
        }

        logger.info("Aggiornamento reparto completato: {}", id);
        return response;
    }

    @GetMapping("/get-reparti")
    public RepartoResponse trovaTutti() {
        RepartoResponse response = new RepartoResponse();
        logger.info("Richiesta REST per visualizzare tutti i reparti");

        List<Reparto> reparti = repartoService.trovaTutti();
        response.setReparti(reparti);

        logger.info("Restituiti {} reparti", reparti.size());
        return response;
    }

    @GetMapping("/reparto/{id}")
    public RepartoResponse trovaPerId(@PathVariable int id) {
        RepartoResponse response = new RepartoResponse();
        logger.info("Richiesta REST per cercare reparto ID: {}", id);

        Reparto reparto = repartoService.trovaPerId(id);

        if (reparto != null) {
            response.setReparto(reparto);
        } else {
            response.setMessaggio("Reparto non trovato");
            response.setEsitoPositivo(false);
        }

        logger.info("Ricerca reparto completata: {}", id);
        return response;
    }

    @DeleteMapping("/delete/{id}")
    public RepartoResponse elimina(@PathVariable int id) {
        RepartoResponse response = new RepartoResponse();
        logger.info("Richiesta REST per eliminare reparto ID: {}", id);

        response.setMessaggio(repartoService.validaId(id));

        if (StringUtils.isEmpty(response.getMessaggio())) {
            Reparto reparto = repartoService.trovaPerId(id);
            repartoService.elimina(id);
            response.setReparto(reparto);
        } else {
            response.setEsitoPositivo(false);
        }

        logger.info("Eliminazione reparto completata: {}", id);
        return response;
    }
}
