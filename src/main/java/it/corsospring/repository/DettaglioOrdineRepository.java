package it.corsospring.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import it.corsospring.chiaviComposte.DettaglioOrdineId;
import it.corsospring.entità.DettaglioOrdine;

public interface DettaglioOrdineRepository extends JpaRepository<DettaglioOrdine, DettaglioOrdineId>{
	List<DettaglioOrdine> findByOrdine_CodiceOrdine(int codiceOrdine);
		
	boolean existsByOrdine_CodiceOrdine(int codiceOrdine);
	
}
