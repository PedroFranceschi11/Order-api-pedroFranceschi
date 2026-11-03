package com.pedrofranceschi.orderapi.repositories;

import com.pedrofranceschi.orderapi.entities.Fornecedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {

    List<Fornecedor> findByNomeContainingIgnoreCase (String nome);

    boolean existsByCNPJ(String CNPJ);

    boolean existsByContato(String contato);

    boolean existsByCNPJAndIdNot(String CNPJ, Long fornecedorId);
}

