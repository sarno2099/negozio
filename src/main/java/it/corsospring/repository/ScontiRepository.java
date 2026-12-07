package it.corsospring.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import it.corsospring.entità.Sconti;

public interface ScontiRepository extends JpaRepository<Sconti, Integer>{
	List<Sconti> findByCartaFedelta_CodiceCarta(Integer codiceCarta);
	
	List<Sconti> findByCartaFedelta_Cliente_CodiceCliente(int codiceCliente);
}
