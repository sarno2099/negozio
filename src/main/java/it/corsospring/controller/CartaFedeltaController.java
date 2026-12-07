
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

import it.corsospring.entità.CartaFedelta;
import it.corsospring.response.CartaFedeltaResponse;
import it.corsospring.service.CartaFedeltaService;

@RestController
@RequestMapping("/carte-fedelta")
public class CartaFedeltaController {

    private static final Logger logger = LoggerFactory.getLogger(CartaFedeltaController.class);

    @Autowired
    private CartaFedeltaService cartaFedeltaService;

    @PostMapping("/add")
    public CartaFedeltaResponse salva(@RequestBody CartaFedelta carta) {

        CartaFedeltaResponse response = new CartaFedeltaResponse();

        logger.info("Richiesta REST per salvare una carta fedeltà");

        String messaggio = cartaFedeltaService.validaInserimentoCartaFedelta(carta);

        if (StringUtils.isEmpty(messaggio)) {

            CartaFedelta salvata = cartaFedeltaService.salva(carta);

            response.setCartaFedelta(salvata);

            logger.info("Salvataggio carta fedeltà completato");

        } else {

            response.setMessaggio(messaggio);
            response.setEsitoPositivo(false);
        }

        return response;
    }

    @PutMapping("/update/{codiceCarta}")
    public CartaFedeltaResponse aggiorna(
            @PathVariable int codiceCarta,
            @RequestBody CartaFedelta carta) {

        CartaFedeltaResponse response = new CartaFedeltaResponse();

        logger.info("Richiesta REST per aggiornare carta fedeltà");

        String messaggio = cartaFedeltaService.validaId(codiceCarta);

        if (StringUtils.isEmpty(messaggio)) {

            carta.setCodiceCarta(codiceCarta);

            messaggio = cartaFedeltaService.validaAggiornamentoCartaFedelta(carta);

            if (StringUtils.isEmpty(messaggio)) {

                CartaFedelta aggiornata = cartaFedeltaService.aggiorna(carta);

                response.setCartaFedelta(aggiornata);

                logger.info("Aggiornamento carta fedeltà completato");

            } else {

                response.setMessaggio(messaggio);
                response.setEsitoPositivo(false);
            }

        } else {

            response.setMessaggio(messaggio);
            response.setEsitoPositivo(false);
        }

        return response;
    }

    @GetMapping("/get-carte")
    public CartaFedeltaResponse trovaTutte() {

        CartaFedeltaResponse response = new CartaFedeltaResponse();

        logger.info("Richiesta REST per visualizzare tutte le carte fedeltà");

        List<CartaFedelta> carte = cartaFedeltaService.trovaTutti();

        response.setCarteFedelta(carte);

        logger.info("Restituite {} carte fedeltà", carte.size());

        return response;
    }

    @GetMapping("/carta/{codiceCarta}")
    public CartaFedeltaResponse trovaPerId(@PathVariable int codiceCarta) {

        CartaFedeltaResponse response = new CartaFedeltaResponse();

        logger.info("Richiesta REST per cercare carta fedeltà");

        String messaggio = cartaFedeltaService.validaId(codiceCarta);

        if (StringUtils.isEmpty(messaggio)) {

            CartaFedelta carta = cartaFedeltaService.trovaPerId(codiceCarta);

            response.setCartaFedelta(carta);

            logger.info("Carta fedeltà trovata");

        } else {

            response.setMessaggio(messaggio);
            response.setEsitoPositivo(false);
        }

        return response;
    }

    @DeleteMapping("/delete/{codiceCarta}")
    public CartaFedeltaResponse elimina(@PathVariable int codiceCarta) {

        CartaFedeltaResponse response = new CartaFedeltaResponse();

        logger.info("Richiesta REST per eliminare carta fedeltà");

        String messaggio = cartaFedeltaService.validaId(codiceCarta);

        if (StringUtils.isEmpty(messaggio)) {

            CartaFedelta carta = cartaFedeltaService.trovaPerId(codiceCarta);

            cartaFedeltaService.elimina(codiceCarta);

            response.setCartaFedelta(carta);

            logger.info("Eliminazione carta fedeltà completata");

        } else {

            response.setMessaggio(messaggio);
            response.setEsitoPositivo(false);
        }

        return response;
    }
}
