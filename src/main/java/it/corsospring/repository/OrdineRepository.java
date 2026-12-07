package it.corsospring.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import it.corsospring.entità.Ordine;

public interface OrdineRepository extends JpaRepository<Ordine, Integer>{

}
