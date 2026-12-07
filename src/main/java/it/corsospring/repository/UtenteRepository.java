package it.corsospring.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import it.corsospring.entità.Utenti;

public interface UtenteRepository extends JpaRepository<Utenti, String> {

}