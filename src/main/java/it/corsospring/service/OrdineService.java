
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

import it.corsospring.entità.Cliente;
import it.corsospring.entità.DettaglioOrdine;
import it.corsospring.entità.Ordine;
import it.corsospring.repository.DettaglioOrdineRepository;
import it.corsospring.repository.OrdineRepository;

@Service
public class OrdineService {

	private static final Logger logger = LoggerFactory.getLogger(OrdineService.class);

	@Autowired
	private OrdineRepository ordineRepository;

	@Autowired
	private ClienteService clienteService;

	@Autowired
	private DettaglioOrdineRepository dettaglioOrdineRepository;
	
	@Transactional
	public Ordine salva(Ordine ordine) {

		ordine.setCodiceOrdine(null);

		Cliente cliente = clienteService.trovaPerId(ordine.getCliente().getCodiceCliente());

		ordine.setCliente(cliente);
		ordine.setTotaleOrdineCalcolato(BigDecimal.ZERO);

		Ordine salvato = ordineRepository.save(ordine);

		logger.info("Salvato ordine: {}", salvato.getCodiceOrdine());

		return salvato;
	}

	@Transactional
	public Ordine aggiorna(Ordine ordine) {

		Ordine esistente = trovaPerId(ordine.getCodiceOrdine());

		if (dettaglioOrdineRepository.existsByOrdine_CodiceOrdine(ordine.getCodiceOrdine())) {
			throw new IllegalArgumentException("Impossibile modificare un ordine che contiene già dei prodotti");
		}

		Cliente cliente = clienteService.trovaPerId(ordine.getCliente().getCodiceCliente());

		esistente.setCliente(cliente);
		esistente.setDataOrdine(ordine.getDataOrdine());

		Ordine aggiornato = ordineRepository.save(esistente);

		aggiornaTotale(aggiornato.getCodiceOrdine());

		logger.info("Aggiornato ordine: {}", aggiornato.getCodiceOrdine());

		return aggiornato;
	}

	public List<Ordine> trovaTutti() {

		return ordineRepository.findAll();
	}

	public Ordine trovaPerId(int id) {

		Optional<Ordine> risultato = ordineRepository.findById(id);

		if (risultato.isEmpty()) {
			throw new NoSuchElementException("Ordine inesistente");
		}

		return risultato.get();
	}

	@Transactional
	public void elimina(int id) {

		Ordine ordine = trovaPerId(id);

		List<DettaglioOrdine> dettagli = dettaglioOrdineRepository.findByOrdine_CodiceOrdine(id);

		for (DettaglioOrdine dettaglio : dettagli) {
			dettaglioOrdineRepository.delete(dettaglio);
		}

		ordineRepository.delete(ordine);

		logger.info("Eliminato ordine e relativi dettagli: {}", id);
	}

	@Transactional
	public void aggiornaTotale(int codiceOrdine) {

		Ordine ordine = trovaPerId(codiceOrdine);

		List<DettaglioOrdine> dettagli = dettaglioOrdineRepository.findByOrdine_CodiceOrdine(codiceOrdine);

		BigDecimal totale = BigDecimal.ZERO;

		for (DettaglioOrdine dettaglio : dettagli) {

			if (dettaglio.getTotaleRigaCalcolato() != null) {
				totale = totale.add(dettaglio.getTotaleRigaCalcolato());
			}
		}

		ordine.setTotaleOrdineCalcolato(totale);

		ordineRepository.save(ordine);

		logger.info("Aggiornato totale ordine {}: {}", codiceOrdine, totale);
	}

	public String validaId(int id) {

		if (id <= 0) {
			return "ID non valido";
		}

		return null;
	}

	public String validaInserimentoOrdine(Ordine ordine) {

		if (ordine == null) {
			return "Ordine non valido";
		}

		if (ordine.getDataOrdine() == null) {
			return "Data ordine obbligatoria";
		}

		if (ordine.getCliente() == null || ordine.getCliente().getCodiceCliente() == null
				|| ordine.getCliente().getCodiceCliente() <= 0) {
			return "Codice cliente non valido";
		}

		return null;
	}

	public String validaAggiornamentoOrdine(Ordine ordine) {

		if (ordine == null) {
			return "Ordine non valido";
		}

		if (ordine.getCodiceOrdine() == null || ordine.getCodiceOrdine() <= 0) {
			return "ID ordine non valido";
		}

		if (ordine.getDataOrdine() == null) {
			return "Data ordine obbligatoria";
		}

		return null;
	}
}
