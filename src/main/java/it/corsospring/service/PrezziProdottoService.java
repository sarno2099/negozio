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
import jakarta.transaction.Transactional;

@Service
public class PrezziProdottoService {

    @Autowired
    private PrezziProdottoRepository prezziProdottoRepository;
    @Autowired
    private ProdottoRepository prodottoRepository;
    
    @Transactional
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
    
    @Transactional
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
    
    @Transactional
    public void elimina(int codiceProdotto, LocalDate dataInizio, LocalDate dataFine) {

        PrezziProdottoId id = new PrezziProdottoId(codiceProdotto, dataInizio, dataFine);

        if (!prezziProdottoRepository.existsById(id)) {
            throw new NoSuchElementException("Prezzo prodotto non trovato");
        }

        prezziProdottoRepository.deleteById(id);
    }
    
    public String validaInserimentoPrezzo(PrezziProdotto pp) {

        if (pp == null || pp.getId() == null) {
            return "Dati prezzo obbligatori";
        }
        
        if (pp.getPrezzo() == null || pp.getPrezzo().scale() > 2) {
            return "Prezzo non valido: massimo due decimali";
        }

        if (pp.getIva() == null || pp.getIva().scale() > 2) {
            return "IVA non valida: massimo due decimali";
        }

        if (pp.getId().getCodiceProdotto() == null ||
            pp.getId().getCodiceProdotto() <= 0) {
            return "Codice prodotto non valido";
        }

        if (pp.getId().getDataInizio() == null ||
            pp.getId().getDataFine() == null) {
            return "Date obbligatorie";
        }

        if (!pp.getId().getDataInizio().isBefore(pp.getId().getDataFine())) {
            return "La data di inizio deve essere precedente alla data di fine";
        }

        if (!prodottoRepository.existsById(pp.getId().getCodiceProdotto())) {
            return "Prodotto non trovato";
        }

        return "";
    }
    
    public String verificaDate(PrezziProdotto nuovoPrezzo) {

        List<PrezziProdotto> prezzi = prezziProdottoRepository.findAll();

        for (PrezziProdotto prezzo : prezzi) {

            if (prezzo.getId().equals(nuovoPrezzo.getId())) {
                continue;
            }

            if (prezzo.getId().getCodiceProdotto().equals(
                    nuovoPrezzo.getId().getCodiceProdotto())) {

                if (!nuovoPrezzo.getId().getDataInizio().isAfter(prezzo.getId().getDataFine()) &&
                    !nuovoPrezzo.getId().getDataFine().isBefore(prezzo.getId().getDataInizio())) {

                    return "Le date si sovrappongono";
                }
            }
        }

        return "";
    }
    
    public PrezziProdotto trovaPrezzoPerData(int codiceProdotto, LocalDate data) {

        List<PrezziProdotto> prezzi =
            prezziProdottoRepository.findById_CodiceProdotto(codiceProdotto);

        for (PrezziProdotto prezzo : prezzi) {

            if (!data.isBefore(prezzo.getId().getDataInizio()) &&
                !data.isAfter(prezzo.getId().getDataFine())) {

                return prezzo;
            }
        }

        return null;
    }
}