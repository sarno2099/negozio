
package it.corsospring.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.corsospring.chiaviComposte.DettaglioOrdineId;
import it.corsospring.entità.DettaglioOrdine;
import it.corsospring.entità.Ordine;
import it.corsospring.entità.PrezziProdotto;
import it.corsospring.entità.Prodotto;
import it.corsospring.entità.Sconti;
import it.corsospring.repository.DettaglioOrdineRepository;
import java.math.RoundingMode;

@Service
public class DettaglioOrdineService {

	private static final Logger logger = LoggerFactory.getLogger(DettaglioOrdineService.class);

	@Autowired
	private DettaglioOrdineRepository dettaglioOrdineRepository;

	@Autowired
	private OrdineService ordineService;

	@Autowired
	private ProdottoService prodottoService;

	@Autowired
	private PrezziProdottoService prezziProdottoService;

	@Autowired
	private ScontiService scontiService;

	@Transactional
	public DettaglioOrdine salva(DettaglioOrdine dettaglio) {

		Ordine ordine = ordineService.trovaPerId(dettaglio.getOrdine().getCodiceOrdine());

		Prodotto prodotto = prodottoService.trovaPerId(dettaglio.getProdotto().getCodiceProdotto());

		List<DettaglioOrdine> dettagli = dettaglioOrdineRepository.findByOrdine_CodiceOrdine(ordine.getCodiceOrdine());

		int progressivo = dettagli.size() + 1;

		DettaglioOrdineId id = new DettaglioOrdineId(ordine.getCodiceOrdine(), progressivo);

		prodottoService.aggiornaQuantita(prodotto.getCodiceProdotto(), -dettaglio.getQuantitaOrdinata());

		dettaglio.setId(id);
		dettaglio.setOrdine(ordine);
		dettaglio.setProdotto(prodotto);

		BigDecimal totale = calcoloTotaleRiga(dettaglio);

		dettaglio.setTotaleRigaCalcolato(totale);

		DettaglioOrdine salvato = dettaglioOrdineRepository.save(dettaglio);

		ordineService.aggiornaTotale(ordine.getCodiceOrdine());

		logger.info("Salvato dettaglio ordine: {}", salvato.getId());

		return salvato;
	}

	@Transactional
	public DettaglioOrdine aggiorna(DettaglioOrdine dettaglio) {

		DettaglioOrdine esistente = trovaPerId(dettaglio.getId());

		Prodotto prodotto = prodottoService.trovaPerId(dettaglio.getProdotto().getCodiceProdotto());

		// Restituisce la vecchia quantità al magazzino
		prodottoService.aggiornaQuantita(esistente.getProdotto().getCodiceProdotto(), esistente.getQuantitaOrdinata());

		// Sottrae la nuova quantità dal magazzino
		prodottoService.aggiornaQuantita(prodotto.getCodiceProdotto(), -dettaglio.getQuantitaOrdinata());

		esistente.setProdotto(prodotto);
		esistente.setQuantitaOrdinata(dettaglio.getQuantitaOrdinata());

		// Calcola il totale usando l'ordine recuperato dal database
		BigDecimal totale = calcoloTotaleRiga(esistente);

		esistente.setTotaleRigaCalcolato(totale);

		DettaglioOrdine aggiornato = dettaglioOrdineRepository.save(esistente);

		ordineService.aggiornaTotale(aggiornato.getOrdine().getCodiceOrdine());

		logger.info("Aggiornato dettaglio ordine: {}", aggiornato.getId());

		return aggiornato;
	}

	public List<DettaglioOrdine> trovaTutti() {
		return dettaglioOrdineRepository.findAll();
	}

	public DettaglioOrdine trovaPerId(DettaglioOrdineId id) {

		Optional<DettaglioOrdine> risultato = dettaglioOrdineRepository.findById(id);

		if (risultato.isEmpty()) {
			throw new NoSuchElementException("Dettaglio ordine inesistente");
		}

		return risultato.get();
	}

	@Transactional
	public void elimina(DettaglioOrdineId id) {

		DettaglioOrdine dettaglio = trovaPerId(id);

		int codiceOrdine = dettaglio.getOrdine().getCodiceOrdine();

		// Restituisce la quantità al magazzino
		prodottoService.aggiornaQuantita(dettaglio.getProdotto().getCodiceProdotto(), dettaglio.getQuantitaOrdinata());

		dettaglioOrdineRepository.delete(dettaglio);

		ordineService.aggiornaTotale(codiceOrdine);

		logger.info("Eliminato dettaglio ordine: {}", id);
	}

	public String validaInserimentoDettaglio(DettaglioOrdine dettaglio) {

		if (dettaglio == null) {
			return "Dettaglio ordine non valido";
		}

		if (dettaglio.getOrdine() == null || dettaglio.getOrdine().getCodiceOrdine() == null
				|| dettaglio.getOrdine().getCodiceOrdine() <= 0) {

			return "Codice ordine non valido";
		}

		if (dettaglio.getProdotto() == null || dettaglio.getProdotto().getCodiceProdotto() == null
				|| dettaglio.getProdotto().getCodiceProdotto() <= 0) {

			return "Codice prodotto non valido";
		}

		if (dettaglio.getQuantitaOrdinata() == null || dettaglio.getQuantitaOrdinata() <= 0) {

			return "Quantità ordinata non valida";
		}

		return null;
	}

	public String validaAggiornamentoDettaglio(DettaglioOrdine dettaglio) {

		if (dettaglio == null) {
			return "Dettaglio ordine non valido";
		}

		if (dettaglio.getId() == null) {
			return "ID dettaglio obbligatorio";
		}

		if (dettaglio.getQuantitaOrdinata() == null || dettaglio.getQuantitaOrdinata() <= 0) {

			return "Quantità ordinata non valida";
		}

		if (dettaglio.getProdotto() == null || dettaglio.getProdotto().getCodiceProdotto() == null
				|| dettaglio.getProdotto().getCodiceProdotto() <= 0) {

			return "Codice prodotto non valido";
		}

		return null;
	}

	public BigDecimal calcoloTotaleRiga(DettaglioOrdine dettaglio) {

		int codiceProdotto = dettaglio.getProdotto().getCodiceProdotto();

		LocalDate dataOrdine = dettaglio.getOrdine().getDataOrdine();

		int codiceCliente = dettaglio.getOrdine().getCliente().getCodiceCliente();

		int quantita = dettaglio.getQuantitaOrdinata();

		PrezziProdotto prezzo = prezziProdottoService.trovaPrezzoPerData(codiceProdotto, dataOrdine);

		if (prezzo == null) {
			throw new NoSuchElementException("Prezzo prodotto non trovato");
		}

		Sconti sconto = scontiService.trovaMigliorePerCliente(codiceCliente, dataOrdine);

		BigDecimal percentualeSconto = BigDecimal.ZERO;

		if (sconto != null) {
			percentualeSconto = sconto.getSconto();
		}

		BigDecimal prezzoScontato = prezzo.getPrezzo()
				.multiply(BigDecimal.ONE.subtract(percentualeSconto.divide(new BigDecimal("100"))));

		BigDecimal prezzoConIva = prezzoScontato
				.multiply(BigDecimal.ONE.add(prezzo.getIva().divide(new BigDecimal("100"))));

		BigDecimal totale = prezzoConIva.multiply(new BigDecimal(quantita));

		return totale.setScale(2, RoundingMode.HALF_UP);
	}

	public String validaId(DettaglioOrdineId id) {

		if (!dettaglioOrdineRepository.existsById(id)) {
			return "Dettaglio ordine non trovato";
		}

		return null;
	}

}
