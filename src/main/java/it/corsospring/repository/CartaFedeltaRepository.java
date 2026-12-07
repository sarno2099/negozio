package it.corsospring.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import it.corsospring.entità.CartaFedelta;
import it.corsospring.entità.Cliente;

public interface CartaFedeltaRepository extends JpaRepository<CartaFedelta, Integer> {
    //boolean existsByCliente(Cliente cliente);
    //Optional<CartaFedelta> findByCliente(Cliente cliente);
    
    Optional<CartaFedelta> findByCliente_CodiceCliente(Integer codiceCliente);
}