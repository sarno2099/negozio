package it.corsospring.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import src.main.java.it.corsospring.entità.Prodotto;

public interface ProdottoRepository extends JpaRepository<Prodotto, Integer>{

}
