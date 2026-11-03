package com.pedrofranceschi.orderapi.controller;

import com.pedrofranceschi.orderapi.dto.CategoriaRequestDTO;
import com.pedrofranceschi.orderapi.dto.CategoriaResponseDTO;
import com.pedrofranceschi.orderapi.services.CategoriaService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/categorias")
@AllArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;

    @GetMapping
    public ResponseEntity<List<CategoriaResponseDTO>> findAll() {
        return ResponseEntity.ok(categoriaService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(categoriaService.findByIdResponse(id));
    }

    @GetMapping("/nome/{nome}")
    public ResponseEntity<CategoriaResponseDTO> findByNome(@PathVariable String nome) {
        return ResponseEntity.ok(categoriaService.findByNome(nome));
    }

    @PostMapping
    public ResponseEntity<CategoriaResponseDTO> insert(
            @Valid @RequestBody CategoriaRequestDTO dto) {

        CategoriaResponseDTO response = categoriaService.insert(dto);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.getId())
                .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaRequestDTO dto) {

        return ResponseEntity.ok(categoriaService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        categoriaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}