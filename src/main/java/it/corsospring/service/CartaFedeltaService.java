
package it.corsospring.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.corsospring.entità.CartaFedelta;
import it.corsospring.entità.Cliente;
import it.corsospring.repository.CartaFedeltaRepository;

@Service
public class CartaFedeltaService {

    private static final Logger logger = LoggerFactory.getLogger(CartaFedeltaService.class);

    @Autowired
    private CartaFedeltaRepository cartaFedeltaRepository;

    @Autowired
    private ClienteService clienteService;

    @Transactional
    public CartaFedelta salva(CartaFedelta cartaFedelta) {

        cartaFedelta.setCodiceCarta(null);

        Cliente cliente = clienteService.trovaPerId(
            cartaFedelta.getCliente().getCodiceCliente()
        );

        if (cartaFedeltaRepository.findByCliente_CodiceCliente(cliente.getCodiceCliente()).isPresent()) {
            throw new IllegalStateException("Il cliente possiede già una carta fedeltà");
        }

        cartaFedelta.setCliente(cliente);
        cliente.setCartaFedelta(cartaFedelta);

        CartaFedelta salvata = cartaFedeltaRepository.save(cartaFedelta);

        logger.info("Salvata carta fedeltà: {}", salvata.getCodiceCarta());

        return salvata;
    }

    @Transactional
    public CartaFedelta aggiorna(CartaFedelta cartaFedelta) {

        CartaFedelta esistente = trovaPerId(cartaFedelta.getCodiceCarta());

        esistente.setPunti(cartaFedelta.getPunti());

        CartaFedelta aggiornata = cartaFedeltaRepository.save(esistente);

        logger.info("Aggiornata carta fedeltà: {}", aggiornata.getCodiceCarta());

        return aggiornata;
    }

    public List<CartaFedelta> trovaTutti() {

        return cartaFedeltaRepository.findAll();
    }

    public CartaFedelta trovaPerId(int id) {

        Optional<CartaFedelta> risultato = cartaFedeltaRepository.findById(id);

        if (risultato.isEmpty()) {
            throw new NoSuchElementException("Carta fedeltà inesistente");
        }

        return risultato.get();
    }

    @Transactional
    public void elimina(int id) {

        CartaFedelta cartaFedelta = trovaPerId(id);

        if (cartaFedelta.getSconti() != null && !cartaFedelta.getSconti().isEmpty()) {
            throw new IllegalStateException("Impossibile eliminare la carta: sono presenti sconti associati");
        }

        Cliente cliente = cartaFedelta.getCliente();
        cliente.setCartaFedelta(null);

        cartaFedeltaRepository.delete(cartaFedelta);

        logger.info("Eliminata carta fedeltà: {}", id);
    }

    public String validaId(int id) {

        if (id <= 0) {
            return "ID non valido";
        }

        return null;
    }

    public String validaInserimentoCartaFedelta(CartaFedelta cartaFedelta) {

        if (cartaFedelta == null) {
            return "Carta fedeltà non valida";
        }

        if (cartaFedelta.getPunti() == null || cartaFedelta.getPunti() < 0) {

        	    return "Punti non validi";
        	}

        if (cartaFedelta.getCliente() == null ||
            cartaFedelta.getCliente().getCodiceCliente() == null ||
            cartaFedelta.getCliente().getCodiceCliente() <= 0) {
            return "Codice cliente non valido";
        }
        

        return null;
    }
    
    public String validaAggiornamentoCartaFedelta(CartaFedelta cartaFedelta) {

        if (cartaFedelta == null) {
            return "Carta fedeltà non valida";
        }

        if (cartaFedelta.getPunti() == null ||
        		cartaFedelta.getPunti()<0) {
            return "Punti non validi";
        }
        
        

        return null;
    }
}
