package com.pedrofranceschi.orderapi.controller;

import com.pedrofranceschi.orderapi.dto.MarcaRequestDTO;
import com.pedrofranceschi.orderapi.dto.MarcaResponseDTO;
import com.pedrofranceschi.orderapi.entities.Marca;
import com.pedrofranceschi.orderapi.services.MarcaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/marcas")
@RequiredArgsConstructor
public class MarcaController {

    private final MarcaService marcaService;

    @GetMapping
    public ResponseEntity<List<Marca>> buscarTodasMarcas() {
        return ResponseEntity.ok().body(marcaService.buscarTodasMarcas());
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<Marca> buscarMarcaPorId(@PathVariable Long id) {
        return ResponseEntity.ok().body(marcaService.buscarMarcaPorId(id));
    }

    @GetMapping(value = "/nome/{nome}")
    public ResponseEntity <List<Marca>> buscarMarcaPorNome(@PathVariable String nome){
        return ResponseEntity.ok().body(marcaService.buscarMarcaPorNome(nome));
    }

    @PostMapping
    public ResponseEntity<MarcaResponseDTO> cadastrarMarca(@RequestBody @Valid MarcaRequestDTO marca) {
        MarcaResponseDTO response = marcaService.cadastrarMarca(marca);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<MarcaResponseDTO> atualizarEntidade(@RequestBody @Valid MarcaRequestDTO marca, @PathVariable Long id){
        return ResponseEntity.ok().body(marcaService.atualizarEntidade(marca, id));
    }

    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> removerMarca(@PathVariable Long id) {
        marcaService.removerMarca(id);
        return ResponseEntity.noContent().build();
    }

}
