
package it.corsospring.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.corsospring.entità.Cliente;
import it.corsospring.repository.ClienteRepository;

@Service
public class ClienteService {

    private static final Logger logger = LoggerFactory.getLogger(ClienteService.class);

    @Autowired
    private ClienteRepository clienteRepository;

    @Transactional
    public Cliente salva(Cliente cliente) {

        validaCliente(cliente);

        cliente.setCodiceCliente(null);
        cliente.setNome(cliente.getNome().trim());
        cliente.setCognome(cliente.getCognome().trim());
        cliente.setEmail(cliente.getEmail().trim());

        Cliente salvato = clienteRepository.save(cliente);

        logger.info("Salvato cliente: {}", salvato.getCodiceCliente());

        return salvato;
    }

    @Transactional
    public Cliente aggiorna(Cliente cliente) {

        validaId(cliente.getCodiceCliente());

        validaCliente(cliente);

        if (!clienteRepository.existsById(cliente.getCodiceCliente())) {
            throw new NoSuchElementException("Cliente inesistente");
        }

        cliente.setNome(cliente.getNome().trim());
        cliente.setCognome(cliente.getCognome().trim());
        cliente.setEmail(cliente.getEmail().trim());

        Cliente aggiornato = clienteRepository.save(cliente);

        logger.info("Aggiornato cliente: {}", aggiornato.getCodiceCliente());

        return aggiornato;
    }

    public List<Cliente> trovaTutti() {

        return clienteRepository.findAll();
    }

    public Cliente trovaPerId(int id) {
    	validaId(id);

        Optional<Cliente> risultato = clienteRepository.findById(id);

        if (risultato.isEmpty()) {
            throw new NoSuchElementException("Cliente inesistente");
        }

        return risultato.get();
    }

    @Transactional
    public void elimina(int id) {

        Cliente cliente = trovaPerId(id);

        if (cliente.getCartaFedelta() != null) {
            throw new IllegalArgumentException("Impossibile eliminare il cliente: è associato a una carta fedeltà");
        }
        
        if(cliente.getOrdini() != null){
        	
            throw new IllegalArgumentException("Impossibile eliminare il cliente: è associato ad almeno un ordine");
        }

        clienteRepository.delete(cliente);

        logger.info("Eliminato cliente: {}", id);
    }

    public String validaCliente(Cliente cliente) {

        if (cliente == null) {
            return "Cliente non valido";
        }

        if (cliente.getNome() == null || cliente.getNome().isBlank()) {
            return "Nome obbligatorio";
        }

        if (cliente.getCognome() == null || cliente.getCognome().isBlank()) {
            return "Cognome obbligatorio";
        }

        if (cliente.getEmail() == null || cliente.getEmail().isBlank()) {
            return "Email obbligatoria";
        }

        if (!cliente.getEmail().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return "Email non valida";
        }

        if (cliente.getDataNascita() == null) {
            return "Data di nascita obbligatoria";
        }

        return null;
    }

    public String validaId(int id) {

        if (id <= 0) {
            return "ID non valido";
        }

        return null;
    }
}
