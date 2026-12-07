
package it.corsospring.service;

import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import it.corsospring.entità.Reparto;
import it.corsospring.repository.RepartoRepository;

@Service
public class RepartoService {

    private static final Logger logger =
            LoggerFactory.getLogger(RepartoService.class);

    @Autowired
    private RepartoRepository repartoRepository;

    public Reparto salva(Reparto reparto) {

        validaDescrizione(reparto);

        reparto.setDescrizione(reparto.getDescrizione().trim());

        Reparto salvato = repartoRepository.save(reparto);

        logger.info("Salvato reparto: {}", salvato.getCodiceReparto());

        return salvato;
    }

    public Reparto aggiorna(Reparto reparto) {

        if (reparto == null) {
            throw new IllegalArgumentException("Reparto non valido");
        }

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

    public void elimina(int id) {

        Reparto reparto = trovaPerId(id);

        repartoRepository.delete(reparto);

        logger.info("Eliminato reparto: {}", id);
    }

    private void validaId(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException("ID non valido");
        }
    }

    private void validaDescrizione(Reparto reparto) {

        if (reparto == null || reparto.getDescrizione() == null
                || reparto.getDescrizione().isBlank()) {
            throw new IllegalArgumentException("Descrizione obbligatoria");
        }
    }
}
