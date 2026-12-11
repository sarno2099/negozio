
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

import it.corsospring.entità.Cliente;
import it.corsospring.response.ClienteResponse;
import it.corsospring.service.ClienteService;

@RestController
@RequestMapping("/clienti")
public class ClienteController {
	//classse Giu
    private static final Logger logger = LoggerFactory.getLogger(ClienteController.class);

    @Autowired
    private ClienteService clienteService;

    @PostMapping("/add")
    public ClienteResponse salva(@RequestBody Cliente cliente) {

        ClienteResponse response = new ClienteResponse();

        logger.info("Richiesta REST per salvare un cliente");

        response.setMessaggio(clienteService.validaCliente(cliente));

        if (StringUtils.isEmpty(response.getMessaggio())) {
            Cliente salvato = clienteService.salva(cliente);
            response.setCliente(salvato);
        } else {
            response.setEsitoPositivo(false);
        }

        logger.info("Richiesta salvataggio cliente completata");

        return response;
    }

    @PutMapping("/update/{id}")
    public ClienteResponse aggiorna(@PathVariable int id, @RequestBody Cliente cliente) {

        ClienteResponse response = new ClienteResponse();

        logger.info("Richiesta REST per aggiornare cliente ID: {}", id);

        cliente.setCodiceCliente(id);

        response.setMessaggio(clienteService.validaId(id));

        if (StringUtils.isEmpty(response.getMessaggio())) {
            response.setMessaggio(clienteService.validaCliente(cliente));
        }

        if (StringUtils.isEmpty(response.getMessaggio())) {
            Cliente aggiornato = clienteService.aggiorna(cliente);
            response.setCliente(aggiornato);
        } else {
            response.setEsitoPositivo(false);
        }

        logger.info("Aggiornamento cliente completato: {}", id);

        return response;
    }

    @GetMapping("/get-clienti")
    public ClienteResponse trovaTutti() {

        ClienteResponse response = new ClienteResponse();

        logger.info("Richiesta REST per visualizzare tutti i clienti");

        List<Cliente> clienti = clienteService.trovaTutti();

        response.setClienti(clienti);

        logger.info("Restituiti {} clienti", clienti.size());

        return response;
    }

    @GetMapping("/cliente/{id}")
    public ClienteResponse trovaPerId(@PathVariable int id) {

        ClienteResponse response = new ClienteResponse();

        logger.info("Richiesta REST per cercare cliente ID: {}", id);

        Cliente cliente = clienteService.trovaPerId(id);

        if (cliente != null) {
            response.setCliente(cliente);
        } else {
            response.setMessaggio("Cliente non trovato");
            response.setEsitoPositivo(false);
        }

        logger.info("Ricerca cliente completata: {}", id);

        return response;
    }

    @DeleteMapping("/delete/{id}")
    public ClienteResponse elimina(@PathVariable int id) {

        ClienteResponse response = new ClienteResponse();

        logger.info("Richiesta REST per eliminare cliente ID: {}", id);

        response.setMessaggio(clienteService.validaId(id));

        if (StringUtils.isEmpty(response.getMessaggio())) {
            Cliente cliente = clienteService.trovaPerId(id);
            clienteService.elimina(id);
            response.setCliente(cliente);
        } else {
            response.setEsitoPositivo(false);
        }

        logger.info("Eliminazione cliente completata: {}", id);

        return response;
    }
}
