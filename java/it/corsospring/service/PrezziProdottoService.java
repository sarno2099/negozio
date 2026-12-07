package it.corsospring.service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.corsospring.chiaviComposte.PrezziProdottoId;
import it.corsospring.entità.PrezziProdotto;
import it.corsospring.entità.Prodotto;
import it.corsospring.repository.PrezziProdottoRepository;
import it.corsospring.repository.ProdottoRepository;

@Service
public class PrezziProdottoService {

    @Autowired
    private PrezziProdottoRepository prezziProdottoRepository;
    @Autowired
    private ProdottoRepository prodottoRepository;
    public PrezziProdotto salva(PrezziProdotto pp) {

        int codice = pp.getId().getCodiceProdotto();

        Optional<Prodotto> risultato = prodottoRepository.findById(codice);

        if (risultato.isEmpty()) {
            throw new NoSuchElementException("Prodotto non trovato");
        }

        Prodotto prodotto = risultato.get();

        pp.setProdotto(prodotto);

        return prezziProdottoRepository.save(pp);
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
    
    private void verificaDate(PrezziProdotto nuovoPrezzo) {

        if (!nuovoPrezzo.getId().getDataInizio()
                .isBefore(nuovoPrezzo.getId().getDataFine())) {
            throw new IllegalArgumentException("La data di inizio deve essere precedente alla data di fine");
        }

        List<PrezziProdotto> prezzi = prezziProdottoRepository.findAll();

        for (PrezziProdotto prezzo : prezzi) {

            if (prezzo.getId().getCodiceProdotto().equals(
                    nuovoPrezzo.getId().getCodiceProdotto())) {

                if (!nuovoPrezzo.getId().getDataInizio().isAfter(prezzo.getId().getDataFine()) &&
                    !nuovoPrezzo.getId().getDataFine().isBefore(prezzo.getId().getDataInizio())) {

                    throw new IllegalArgumentException("Le date si sovrappongono");
                }
            }
        }
    }
}