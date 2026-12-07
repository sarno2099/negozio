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

import it.corsospring.entità.Ordine;
import it.corsospring.response.OrdineResponse;
import it.corsospring.service.OrdineService;

@RestController
@RequestMapping("/ordini")
public class OrdineController {

    private static final Logger logger = LoggerFactory.getLogger(OrdineController.class);

    @Autowired
    private OrdineService ordineService;

    @PostMapping("/add")
    public OrdineResponse salva(@RequestBody Ordine ordine) {

        OrdineResponse response = new OrdineResponse();

        logger.info("Richiesta REST per salvare un ordine");

        response.setMessaggio(ordineService.validaInserimentoOrdine(ordine));

        if (StringUtils.isEmpty(response.getMessaggio())) {

            Ordine salvato = ordineService.salva(ordine);

            response.setOrdine(salvato);

        } else {

            response.setEsitoPositivo(false);
        }

        logger.info("Richiesta salvataggio ordine completata");

        return response;
    }

    @PutMapping("/update/{id}")
    public OrdineResponse aggiorna(@PathVariable int id, @RequestBody Ordine ordine) {

        OrdineResponse response = new OrdineResponse();

        logger.info("Richiesta REST per aggiornare ordine ID: {}", id);

        ordine.setCodiceOrdine(id);

        response.setMessaggio(ordineService.validaId(id));

        if (StringUtils.isEmpty(response.getMessaggio())) {

            response.setMessaggio(ordineService.validaAggiornamentoOrdine(ordine));
        }

        if (StringUtils.isEmpty(response.getMessaggio())) {

            Ordine aggiornato = ordineService.aggiorna(ordine);

            response.setOrdine(aggiornato);

        } else {

            response.setEsitoPositivo(false);
        }

        logger.info("Aggiornamento ordine completato: {}", id);

        return response;
    }

    @GetMapping("/get-ordini")
    public OrdineResponse trovaTutti() {

        OrdineResponse response = new OrdineResponse();

        logger.info("Richiesta REST per visualizzare tutti gli ordini");

        List<Ordine> ordini = ordineService.trovaTutti();

        response.setOrdini(ordini);

        logger.info("Restituiti {} ordini", ordini.size());

        return response;
    }

    @GetMapping("/ordine/{id}")
    public OrdineResponse trovaPerId(@PathVariable int id) {

        OrdineResponse response = new OrdineResponse();

        logger.info("Richiesta REST per cercare ordine ID: {}", id);

        Ordine ordine = ordineService.trovaPerId(id);

        if (ordine != null) {

            response.setOrdine(ordine);

        } else {

            response.setMessaggio("Ordine non trovato");

            response.setEsitoPositivo(false);
        }

        logger.info("Ricerca ordine completata: {}", id);

        return response;
    }

    @DeleteMapping("/delete/{id}")
    public OrdineResponse elimina(@PathVariable int id) {

        OrdineResponse response = new OrdineResponse();

        logger.info("Richiesta REST per eliminare ordine ID: {}", id);

        response.setMessaggio(ordineService.validaId(id));

        if (StringUtils.isEmpty(response.getMessaggio())) {

            Ordine ordine = ordineService.trovaPerId(id);

            ordineService.elimina(id);

            response.setOrdine(ordine);

        } else {

            response.setEsitoPositivo(false);
        }

        logger.info("Eliminazione ordine completata: {}", id);

        return response;
    }
}
