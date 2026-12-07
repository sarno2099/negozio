package it.corsospring.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import it.corsospring.chiaviComposte.PrezziProdottoId;
import it.corsospring.entità.PrezziProdotto;

public interface PrezziProdottoRepository extends JpaRepository<PrezziProdotto, PrezziProdottoId> {

	List<PrezziProdotto> findById_CodiceProdotto(int codiceProdotto);
}