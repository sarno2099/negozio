
package it.corsospring.controller;

import it.corsospring.service.RepartoService;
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

import it.corsospring.entità.Prodotto;
import it.corsospring.response.ProdottoResponse;
import it.corsospring.service.ProdottoService;

@RestController
@RequestMapping("/prodotti")
public class ProdottoController {

    private final RepartoService repartoService;

	private static final Logger logger = LoggerFactory.getLogger(ProdottoController.class);

    @Autowired
    private ProdottoService prodottoService;

	ProdottoController(RepartoService repartoService) {
		this.repartoService = repartoService;
	}

	@PostMapping("/add")
	public ProdottoResponse salva(@RequestBody Prodotto prodotto) {
	    ProdottoResponse response = new ProdottoResponse();
	    logger.info("Richiesta REST per salvare un prodotto");

	    response.setMessaggio(prodottoService.validaInserimentoProdotto(prodotto));

	    if (StringUtils.isEmpty(response.getMessaggio())) {
	        Prodotto salvato = prodottoService.salva(prodotto);
	        response.setProdotto(salvato);
	    } else {
	        response.setEsitoPositivo(false);
	    }

	    logger.info("Richiesta salvataggio prodotto completata");
	    return response;
	}

	@PutMapping("/update/{id}")
	public ProdottoResponse aggiorna(@PathVariable int id, @RequestBody Prodotto prodotto) {
	    ProdottoResponse response = new ProdottoResponse();
	    logger.info("Richiesta REST per aggiornare prodotto ID: {}", id);

	    prodotto.setCodiceProdotto(id);

	    response.setMessaggio(prodottoService.validaId(id));

	    if (StringUtils.isEmpty(response.getMessaggio())) {
	        response.setMessaggio(prodottoService.validaInserimentoProdotto(prodotto));
	    }

	    if (StringUtils.isEmpty(response.getMessaggio())) {
	        Prodotto aggiornato = prodottoService.aggiorna(prodotto);
	        response.setProdotto(aggiornato);
	    } else {
	        response.setEsitoPositivo(false);
	    }

	    logger.info("Richiesta aggiornamento prodotto completata: {}", id);
	    return response;
	}

    @GetMapping("/get-prodotti")
    public ProdottoResponse trovaTutti() {
        ProdottoResponse response = new ProdottoResponse();
        logger.info("Richiesta REST per visualizzare tutti i prodotti");

        List<Prodotto> prodotti = prodottoService.trovaTutti();
        response.setProdotti(prodotti);

        logger.info("Restituiti {} prodotti", prodotti.size());
        return response;
    }

    @GetMapping("/prodotto/{id}")
    public ProdottoResponse trovaPerId(@PathVariable int id) {
        ProdottoResponse response = new ProdottoResponse();
        logger.info("Richiesta REST per cercare prodotto ID: {}", id);

        Prodotto prodotto = prodottoService.trovaPerId(id);
    
        if (prodotto != null) {
            response.setProdotto(prodotto);
        } else {
            response.setMessaggio("Prodotto non trovato");
            response.setEsitoPositivo(false);
        }

        logger.info("Ricerca prodotto completata: {}", id);
        return response;
    }

    @DeleteMapping("/delete/{id}")
    public ProdottoResponse elimina(@PathVariable int id) {
        ProdottoResponse response = new ProdottoResponse();
        logger.info("Richiesta REST per eliminare prodotto ID: {}", id);

        response.setMessaggio(prodottoService.validaId(id));
   
        
        if (StringUtils.isEmpty(response.getMessaggio())) {
            Prodotto prodotto = prodottoService.trovaPerId(id);
            prodottoService.elimina(id);
            response.setProdotto(prodotto);
        } else {
            response.setEsitoPositivo(false);
        }

        logger.info("Richiesta eliminazione prodotto completata: {}", id);
        return response;
    }
}
