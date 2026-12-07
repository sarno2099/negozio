package it.corsospring.service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.corsospring.entità.PrezziProdotto;
import it.corsospring.chiaviComposte.PrezziProdottoId;
import it.corsospring.repository.PrezziProdottoRepository;

@Service
public class PrezziProdottoService {

    @Autowired
    private PrezziProdottoRepository prezziProdottoRepository;

    public PrezziProdotto salva(PrezziProdotto prezziProdotto) {

        if (prezziProdotto == null || prezziProdotto.getId() == null) {
            throw new IllegalArgumentException("Dati del prezzo prodotto obbligatori");
        }

        if (prezziProdotto.getPrezzo() <= 0 || prezziProdotto.getIva() <= 0) {
            throw new IllegalArgumentException("Prezzo e IVA obbligatori");
        }

        if (prezziProdotto.getProdotto() == null) {
            throw new IllegalArgumentException("Prodotto obbligatorio");
        }

        if (prezziProdotto.getId().getDataInizio() == null ||
            prezziProdotto.getId().getDataFine() == null) {
            throw new IllegalArgumentException("Date obbligatorie");
        }

        if (!prezziProdotto.getId().getDataFine()
                .isAfter(prezziProdotto.getId().getDataInizio())) {
            throw new IllegalArgumentException("La data fine deve essere successiva alla data inizio");
        }

        return prezziProdottoRepository.save(prezziProdotto);
    }

    public PrezziProdotto aggiorna(PrezziProdotto prezziProdotto) {

        PrezziProdottoId id = prezziProdotto.getId();

        Optional<PrezziProdotto> risultato = prezziProdottoRepository.findById(id);

        if (risultato.isEmpty()) {
            throw new NoSuchElementException("Prezzo prodotto non trovato");
        }

        return prezziProdottoRepository.save(prezziProdotto);
    }

    public List<PrezziProdotto> trovaTutti() {

        return prezziProdottoRepository.findAll();
    }

    public PrezziProdotto trovaPerId(int codiceProdotto, LocalDate dataInizio, LocalDate dataFine) {

        PrezziProdottoId id = new PrezziProdottoId(codiceProdotto, dataInizio, dataFine);

        Optional<PrezziProdotto> risultato = prezziProdottoRepository.findById(id);

        if (risultato.isEmpty()) {
            throw new NoSuchElementException("Prezzo prodotto non trovato");
        }

        return risultato.get();
    }

    public void elimina(int codiceProdotto, LocalDate dataInizio, LocalDate dataFine) {

        PrezziProdottoId id = new PrezziProdottoId(codiceProdotto, dataInizio, dataFine);

        if (!prezziProdottoRepository.existsById(id)) {
            throw new NoSuchElementException("Prezzo prodotto non trovato");
        }

        prezziProdottoRepository.deleteById(id);
    }
}