package com.pedrofranceschi.orderapi.controller;

import com.pedrofranceschi.orderapi.dto.FornecedorRequestDTO;
import com.pedrofranceschi.orderapi.dto.FornecedorResponseDTO;
import com.pedrofranceschi.orderapi.entities.Fornecedor;
import com.pedrofranceschi.orderapi.services.FornecedorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/fornecedores")
@RequiredArgsConstructor
public class FornecedorController {

    private final FornecedorService fornecedorService;

    @GetMapping
    public ResponseEntity<List<Fornecedor>> buscarTodosFornecedores() {
        return ResponseEntity.ok().body(fornecedorService.buscarTodosFornecedores());
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<Fornecedor> buscarPorFornecedorId(@PathVariable Long id) {
        return ResponseEntity.ok().body(fornecedorService.buscarPorFornecedorId(id));
    }

    @GetMapping(value = "/nome/{nome}")
    public ResponseEntity <List<Fornecedor>> buscarFornecedorPorNome(@PathVariable String nome) {
        return ResponseEntity.ok().body(fornecedorService.buscarFornecedorPorNome(nome));
    }

    @PostMapping
    public ResponseEntity<FornecedorResponseDTO> cadastrarFornecedor(@RequestBody @Valid FornecedorRequestDTO fornecedor) {
        FornecedorResponseDTO response = fornecedorService.cadastrarFornecedor(fornecedor);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FornecedorResponseDTO> atualizarFornecedor(@RequestBody @Valid FornecedorRequestDTO fornecedor, @PathVariable  Long id){
        return ResponseEntity.ok().body(fornecedorService.atualizarFornecedor(fornecedor, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removerFornecedor(@PathVariable Long id) {
        fornecedorService.removerFornecedor(id);
        return ResponseEntity.noContent().build();
    }
}
