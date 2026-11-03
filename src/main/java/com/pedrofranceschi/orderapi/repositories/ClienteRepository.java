package com.pedrofranceschi.orderapi.repositories;

import com.pedrofranceschi.orderapi.entities.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long>{

    List<Cliente> findByNomeContainingIgnoreCase(String nome);

    boolean existsByCNPJ(String CNPJ);

    boolean existsByContato(String contato);

    boolean existsByCNPJAndIdNot(String CNPJ, Long clienteId);

    boolean existsByContatoAndIdNot(String contato, Long clienteId);
}
