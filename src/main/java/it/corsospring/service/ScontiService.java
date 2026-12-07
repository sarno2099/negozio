
package it.corsospring.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.corsospring.entità.CartaFedelta;
import it.corsospring.entità.Sconti;
import it.corsospring.repository.ScontiRepository;

@Service
public class ScontiService {

	private static final Logger logger = LoggerFactory.getLogger(ScontiService.class);

	@Autowired
	private ScontiRepository scontiRepository;

	@Autowired
	private CartaFedeltaService cartaFedeltaService;

	@Transactional
	public Sconti salva(Sconti sconto) {

		if (sconto.getCartaFedelta() != null) {

			CartaFedelta carta = cartaFedeltaService.trovaPerId(sconto.getCartaFedelta().getCodiceCarta());

			sconto.setCartaFedelta(carta);
		}

		Sconti salvato = scontiRepository.save(sconto);

		logger.info("Salvato sconto: {}", salvato.getCodiceSconto());

		return salvato;
	}

	@Transactional
	public Sconti aggiorna(Sconti sconto) {

		Sconti esistente = trovaPerId(sconto.getCodiceSconto());

		if (sconto.getCartaFedelta() != null) {

			CartaFedelta carta = cartaFedeltaService.trovaPerId(sconto.getCartaFedelta().getCodiceCarta());

			esistente.setCartaFedelta(carta);

		} else {

			esistente.setCartaFedelta(null);
		}

		esistente.setDataInizio(sconto.getDataInizio());
		esistente.setDataFine(sconto.getDataFine());
		esistente.setSconto(sconto.getSconto());

		Sconti aggiornato = scontiRepository.save(esistente);

		logger.info("Aggiornato sconto: {}", aggiornato.getCodiceSconto());

		return aggiornato;
	}

	public List<Sconti> trovaTutti() {

		return scontiRepository.findAll();
	}

	public Sconti trovaPerId(int id) {

		Optional<Sconti> risultato = scontiRepository.findById(id);

		if (risultato.isEmpty()) {
			throw new NoSuchElementException("Sconto inesistente");
		}

		return risultato.get();
	}

	@Transactional
	public void elimina(int id) {

		Sconti sconto = trovaPerId(id);

		scontiRepository.delete(sconto);

		logger.info("Eliminato sconto: {}", id);
	}

	public String validaSconto(Sconti sconto) {

		if (sconto == null) {
			return "Sconto non valido";
		}

		if (sconto.getCartaFedelta() != null && sconto.getCartaFedelta().getCodiceCarta() == null) {
			return "Identificativo carta fedeltà obbligatorio";
		}

		if (sconto.getDataInizio() == null) {
			return "Data inizio obbligatoria";
		}

		if (sconto.getDataFine() == null) {
			return "Data fine obbligatoria";
		}

		if (sconto.getDataFine().isBefore(sconto.getDataInizio())) {
			return "La data fine non può essere precedente alla data inizio";
		}

		if (sconto.getSconto() == null) {
			return "Percentuale sconto obbligatoria";
		}

		if (sconto.getSconto().compareTo(BigDecimal.ZERO) < 0
				|| sconto.getSconto().compareTo(new BigDecimal("100")) > 0) {
			return "Lo sconto deve essere compreso tra 0 e 100";
		}

		return null;
	}

	public String validaDatiAggiornamento(Sconti sconto) {

		if (sconto == null) {
			return "Sconto non valido";
		}

		if (sconto.getDataInizio() == null) {
			return "Data inizio obbligatoria";
		}

		if (sconto.getDataFine() == null) {
			return "Data fine obbligatoria";
		}

		if (sconto.getDataFine().isBefore(sconto.getDataInizio())) {
			return "La data fine non può essere precedente alla data inizio";
		}

		if (sconto.getSconto() == null) {
			return "Valore sconto obbligatorio";
		}

		if (sconto.getSconto().compareTo(BigDecimal.ZERO) < 0
				|| sconto.getSconto().compareTo(new BigDecimal("100")) > 0) {
			return "Lo sconto deve essere compreso tra 0 e 100";
		}

		return null;
	}

	public String validaId(int id) {

		if (id <= 0) {
			return "ID non valido";
		}

		return null;
	}

	public Sconti trovaMigliorePerCliente(int codiceCliente, LocalDate dataOrdine) {

		List<Sconti> sconti = scontiRepository.findByCartaFedelta_Cliente_CodiceCliente(codiceCliente);

		Sconti migliore = null;

		for (Sconti sconto : sconti) {

			if (!dataOrdine.isBefore(sconto.getDataInizio()) && !dataOrdine.isAfter(sconto.getDataFine())) {

				if (migliore == null || sconto.getSconto().compareTo(migliore.getSconto()) > 0) {

					migliore = sconto;
				}
			}
		}

		return migliore;
	}
}
