
package it.corsospring.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import it.corsospring.entità.Prodotto;
import it.corsospring.service.ProdottoService;

@RestController
@RequestMapping("/prodotti")
public class ProdottoController {

    private static final Logger logger =
            LoggerFactory.getLogger(ProdottoController.class);

    @Autowired
    private ProdottoService prodottoService;

    @PostMapping("/add")
    public Prodotto salva(@RequestBody Prodotto prodotto) {

        logger.info("Richiesta REST per salvare un prodotto");

        Prodotto salvato = prodottoService.salva(prodotto);

        logger.info("Richiesta salvataggio prodotto completata");

        return salvato;
    }

    @PutMapping("/update/{id}")
    public Prodotto aggiorna(@PathVariable int id, @RequestBody Prodotto prodotto) {

        logger.info("Richiesta REST per aggiornare prodotto ID: {}", id);

        prodotto.setCodiceProdotto(id);

        Prodotto aggiornato = prodottoService.aggiorna(prodotto);

        logger.info("Aggiornamento prodotto completato: {}", id);

        return aggiornato;
    }

    @GetMapping("/get-prodotti")
    public List<Prodotto> trovaTutti() {

        logger.info("Richiesta REST per visualizzare tutti i prodotti");

        List<Prodotto> prodotti = prodottoService.trovaTutti();

        logger.info("Restituiti {} prodotti", prodotti.size());

        return prodotti;
    }

    @GetMapping("/prodotto/{id}")
    public Prodotto trovaPerId(@PathVariable int id) {

        logger.info("Richiesta REST per cercare prodotto ID: {}", id);

        Prodotto prodotto = prodottoService.trovaPerId(id);

        logger.info("Prodotto trovato: {}", id);

        return prodotto;
    }

    @DeleteMapping("/delete/{id}")
    public void elimina(@PathVariable int id) {

        logger.info("Richiesta REST per eliminare prodotto ID: {}", id);

        prodottoService.elimina(id);

        logger.info("Eliminazione prodotto completata: {}", id);
    }
}
