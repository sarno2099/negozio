
package it.corsospring.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.corsospring.entità.PrezziProdotto;
import it.corsospring.entità.Prodotto;
import it.corsospring.entità.Reparto;
import it.corsospring.repository.PrezziProdottoRepository;
import it.corsospring.repository.ProdottoRepository;

@Service
public class ProdottoService {

    private static final Logger logger = LoggerFactory.getLogger(ProdottoService.class);

    @Autowired
    private ProdottoRepository prodottoRepository;

    @Autowired
    private PrezziProdottoRepository prezziProdottoRepository;

    @Autowired
    private RepartoService repartoService;

    @Transactional
    public Prodotto salva(Prodotto prodotto) {

        prodotto.setCodiceProdotto(null);

        Reparto reparto = repartoService.trovaPerId(
            prodotto.getReparto().getCodiceReparto()
        );

        prodotto.setReparto(reparto);
        prodotto.setDescrizione(prodotto.getDescrizione().trim());

        Prodotto salvato = prodottoRepository.save(prodotto);

        logger.info("Salvato prodotto: {}", salvato.getCodiceProdotto());

        return salvato;
    }

    @Transactional
    public Prodotto aggiorna(Prodotto prodotto) {

        Prodotto esistente = trovaPerId(prodotto.getCodiceProdotto());

        Reparto reparto = repartoService.trovaPerId(
            prodotto.getReparto().getCodiceReparto()
        );

        esistente.setDescrizione(prodotto.getDescrizione().trim());
        esistente.setReparto(reparto);
        esistente.setQuantita(prodotto.getQuantita());

        Prodotto aggiornato = prodottoRepository.save(esistente);

        logger.info("Aggiornato prodotto: {}", aggiornato.getCodiceProdotto());

        return aggiornato;
    }

    public List<Prodotto> trovaTutti() {

        return prodottoRepository.findAll();
    }

    public Prodotto trovaPerId(int id) {

        Optional<Prodotto> risultato = prodottoRepository.findById(id);

        if (risultato.isEmpty()) {
            throw new NoSuchElementException("Prodotto inesistente");
        }

        return risultato.get();
    }

    @Transactional
    public void elimina(int id) {

        Prodotto prodotto = trovaPerId(id);

        List<PrezziProdotto> prezzi = prezziProdottoRepository.findAll();

        for (PrezziProdotto prezzo : prezzi) {

            if (prezzo.getId().getCodiceProdotto() == id) {
                throw new IllegalArgumentException(
                    "Impossibile eliminare: il prodotto ha prezzi associati"
                );
            }
        }

        prodottoRepository.delete(prodotto);

        logger.info("Eliminato prodotto: {}", id);
    }

    public String validaId(int id) {

        if (id <= 0) {
            return "ID non valido";
        }

        return null;
    }

    public String validaInserimentoProdotto(Prodotto prodotto) {

        if (prodotto == null) {
            return "Prodotto non valido";
        }

        if (prodotto.getDescrizione() == null ||
            prodotto.getDescrizione().isBlank()) {
            return "Descrizione obbligatoria";
        }

        if (prodotto.getQuantita() < 0) {
            return "Quantità non valida";
        }

        if (prodotto.getReparto() == null ||
            prodotto.getReparto().getCodiceReparto() == null ||
            prodotto.getReparto().getCodiceReparto() <= 0) {
            return "Codice reparto non valido";
        }

        return null;
    }
    
    @Transactional
    public void aggiornaQuantita(Integer codiceProdotto, Integer variazione) {

        Prodotto prodotto = trovaPerId(codiceProdotto);

        int nuovaQuantita = prodotto.getQuantita() + variazione;

        if (nuovaQuantita < 0) {
            throw new IllegalArgumentException("Quantità disponibile insufficiente");
        }

        prodotto.setQuantita(nuovaQuantita);

        prodottoRepository.save(prodotto);

        logger.info("Aggiornata quantità prodotto {}: {}", codiceProdotto, nuovaQuantita);
    }
}
