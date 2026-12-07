
package it.corsospring.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.corsospring.entità.Prodotto;
import it.corsospring.entità.Reparto;
import it.corsospring.repository.ProdottoRepository;
import it.corsospring.repository.RepartoRepository;

@Service
public class RepartoService {

    private static final Logger logger = LoggerFactory.getLogger(RepartoService.class);

    @Autowired
    private RepartoRepository repartoRepository;

    @Autowired
    private ProdottoRepository prodottoRepository;

    @Transactional
    public Reparto salva(Reparto reparto) {

        validaDescrizione(reparto);

        reparto.setDescrizione(reparto.getDescrizione().trim());

        Reparto salvato = repartoRepository.save(reparto);

        logger.info("Salvato reparto: {}", salvato.getCodiceReparto());

        return salvato;
    }

    @Transactional
    public Reparto aggiorna(Reparto reparto) {

        validaId(reparto.getCodiceReparto());

        validaDescrizione(reparto);

        if (!repartoRepository.existsById(reparto.getCodiceReparto())) {
            throw new NoSuchElementException("Reparto inesistente");
        }

        reparto.setDescrizione(reparto.getDescrizione().trim());

        Reparto aggiornato = repartoRepository.save(reparto);

        logger.info("Aggiornato reparto: {}", aggiornato.getCodiceReparto());

        return aggiornato;
    }

    public List<Reparto> trovaTutti() {

        return repartoRepository.findAll();
    }

    public Reparto trovaPerId(int id) {

        validaId(id);

        Optional<Reparto> risultato = repartoRepository.findById(id);

        if (risultato.isEmpty()) {
            throw new NoSuchElementException("Reparto inesistente");
        }

        return risultato.get();
    }

    @Transactional
    public void elimina(int id) {

        Reparto reparto = trovaPerId(id);

        List<Prodotto> prodotti = prodottoRepository.findAll();

        for (Prodotto prodotto : prodotti) {
            if (prodotto.getReparto().getCodiceReparto() == id) {
                throw new IllegalArgumentException("Impossibile eliminare: reparto associato a prodotti");
            }
        }

        repartoRepository.delete(reparto);

        logger.info("Eliminato reparto: {}", id);
    }

    public String validaDescrizione(Reparto reparto) {

        if (reparto == null || reparto.getDescrizione() == null
                || reparto.getDescrizione().isBlank()) {
            return "Descrizione obbligatoria";
        }

        return null;
    }

    public String validaId(int id) {

        if ( id <= 0) {
            return "ID non valido";
        }

        return null;
    }
}
