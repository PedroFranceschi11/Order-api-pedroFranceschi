package com.pedrofranceschi.orderapi.controller;

import com.pedrofranceschi.orderapi.dto.ProdutoRequestDTO;
import com.pedrofranceschi.orderapi.dto.ProdutoResponseDTO;
import com.pedrofranceschi.orderapi.entities.Produto;
import com.pedrofranceschi.orderapi.services.ProdutoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/produtos")
@RequiredArgsConstructor
public class ProdutoController {

    private final ProdutoService produtoService;

    @GetMapping
    public ResponseEntity<List<Produto>> buscarTodosProdutos() {
        return ResponseEntity.ok().body(produtoService.buscarTodosProdutos());
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<Produto> buscarPorProdutoId(@PathVariable Long id) {
        return ResponseEntity.ok().body(produtoService.buscarPorProdutoId(id));
    }

    @GetMapping(value = "/nome/{nome}")
    public ResponseEntity<List<Produto>> buscarPorNome(@PathVariable String nome) {
        return ResponseEntity.ok().body(produtoService.buscarProdutosPorNome(nome));
    }

    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<ProdutoResponseDTO>> buscarPorCategoriaId(
            @PathVariable Long categoriaId) {

        List<ProdutoResponseDTO> list = produtoService.buscarProdutosPorCategoria(categoriaId);

        return ResponseEntity.ok(list);
    }

    @PostMapping
    public ResponseEntity<ProdutoResponseDTO> cadastrarProduto(@Valid @RequestBody ProdutoRequestDTO dto) {
        ProdutoResponseDTO response = produtoService.cadastrarProduto(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<ProdutoResponseDTO> atualizarProduto(@RequestBody @Valid ProdutoRequestDTO produto, @PathVariable Long id) {
        return ResponseEntity.ok().body(produtoService.atualizarProduto(produto, id));
    }

    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> removerProduto(@PathVariable Long id) {
        produtoService.removerProduto(id);
        return ResponseEntity.noContent().build();
    }
}
