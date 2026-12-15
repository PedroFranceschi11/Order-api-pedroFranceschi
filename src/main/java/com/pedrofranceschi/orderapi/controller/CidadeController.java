package com.pedrofranceschi.orderapi.controller;

import com.pedrofranceschi.orderapi.dto.CidadeRequestDTO;
import com.pedrofranceschi.orderapi.dto.CidadeResponseDTO;
import com.pedrofranceschi.orderapi.entities.Cidade;
import com.pedrofranceschi.orderapi.services.CidadeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/cidades")
@RequiredArgsConstructor
public class CidadeController {

   private final CidadeService cidadeService;

   @GetMapping
    public ResponseEntity<List<Cidade>> buscarTodasCidades() {
       return ResponseEntity.ok().body(cidadeService.buscarTodasCidades());
   }

    @GetMapping(value = "/{id}")
    public ResponseEntity<Cidade> buscarCidadePorId(@PathVariable Long id) {
        return ResponseEntity.ok().body(cidadeService.buscarCidadePorId(id));
    }

    @GetMapping(value = "/estado/{estadoId}")
    public ResponseEntity<List<Cidade>> buscarCidadePorEstadoId(@PathVariable Long estadoId){
       return ResponseEntity.ok().body(cidadeService.buscarCidadePorEstadoId(estadoId));
    }

    @PostMapping
    public ResponseEntity<CidadeResponseDTO> cadastrarCidade(@Valid @RequestBody CidadeRequestDTO cidadeRequestDTO) {
        CidadeResponseDTO response = cidadeService.cadastrarCidade(cidadeRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<CidadeResponseDTO> atualizarCidade(@Valid @RequestBody CidadeRequestDTO cidadeRequestDTO, @PathVariable Long id) {
       return ResponseEntity.ok().body(cidadeService.atualizarCidade(cidadeRequestDTO, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removerCidade(@PathVariable Long id) {
        cidadeService.removerCidade(id);
        return ResponseEntity.noContent().build();
    }

}
