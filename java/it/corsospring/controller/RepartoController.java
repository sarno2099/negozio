
package it.corsospring.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.corsospring.entità.Reparto;
import it.corsospring.service.RepartoService;

@RestController
@RequestMapping("/reparti")
public class RepartoController {

    private static final Logger logger =
            LoggerFactory.getLogger(RepartoController.class);

    @Autowired
    private RepartoService repartoService;

   /* @PostMapping("/add")
    public Reparto salva(@RequestBody Reparto reparto) {

        logger.info("Richiesta REST per salvare un reparto");

        Reparto salvato = repartoService.salva(reparto);

        logger.info("Richiesta salvataggio reparto completata");

        return salvato;
    }*/
    
    @PostMapping("/add")
    public ResponseEntity<?> salva(@RequestBody Reparto reparto) {
        try {
            Reparto salvato = repartoService.salva(reparto);
            return ResponseEntity.ok(salvato);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/update/{id}")
    public Reparto aggiorna(@PathVariable int id, @RequestBody Reparto reparto) {

        logger.info("Richiesta REST per aggiornare reparto ID: {}", id);

        reparto.setCodiceReparto(id);

        Reparto aggiornato = repartoService.aggiorna(reparto);

        logger.info("Aggiornamento reparto completato: {}", id);

        return aggiornato;
    }

    @GetMapping("/get-reparti")
    public List<Reparto> trovaTutti() {

        logger.info("Richiesta REST per visualizzare tutti i reparti");

        List<Reparto> reparti = repartoService.trovaTutti();

        logger.info("Restituiti {} reparti", reparti.size());

        return reparti;
    }

    @GetMapping("/reparto/{id}")
    public Reparto trovaPerId(@PathVariable int id) {

        logger.info("Richiesta REST per cercare reparto ID: {}", id);

        Reparto reparto = repartoService.trovaPerId(id);

        logger.info("Reparto trovato: {}", id);

        return reparto;
    }

    @DeleteMapping("/delete/{id}")
    public void elimina(@PathVariable int id) {

        logger.info("Richiesta REST per eliminare reparto ID: {}", id);

        repartoService.elimina(id);

        logger.info("Eliminazione reparto completata: {}", id);
    }
}
