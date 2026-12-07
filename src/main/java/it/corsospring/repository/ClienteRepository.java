package it.corsospring.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import it.corsospring.entità.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Integer>{

}
