package com.pedrofranceschi.orderapi.controller;

import com.pedrofranceschi.orderapi.entities.Estado;

import com.pedrofranceschi.orderapi.services.EstadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/estados")
@RequiredArgsConstructor
public class EstadoController {

    private final EstadoService estadoService;

    @GetMapping
    public ResponseEntity<List<Estado>> buscarTodosEstados() {
        return ResponseEntity.ok().body(estadoService.buscarTodosEstados());
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<Estado> buscarEstadoPorId(@PathVariable Long id) {
        return ResponseEntity.ok().body(estadoService.buscarEstadoPorId(id));
    }

    @GetMapping(value = "/nome/{nome}")
    public ResponseEntity<List<Estado>> buscarEstadoPorNome(@PathVariable String nome) {
        return ResponseEntity.ok().body(estadoService.buscarEstadoPorNome(nome));
    }

}
