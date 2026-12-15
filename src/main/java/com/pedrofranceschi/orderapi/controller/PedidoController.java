package com.pedrofranceschi.orderapi.controller;
import com.pedrofranceschi.orderapi.dto.PedidoRequestDTO;
import com.pedrofranceschi.orderapi.dto.PedidoResponseDTO;
import com.pedrofranceschi.orderapi.entities.Pedido;
import com.pedrofranceschi.orderapi.services.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/pedidos")
@RequiredArgsConstructor
public class PedidoController {
    private final PedidoService pedidoService;

    @GetMapping
    public ResponseEntity<List<Pedido>> buscarTodosPedidos() {
        return ResponseEntity.ok().body(pedidoService.buscarTodosPedidos());
    }

    @GetMapping(value ="/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok().body(pedidoService.buscarPorId(id));
    }

    @GetMapping(value = "/cliente/{ClienteId}")
    public ResponseEntity<List<Pedido>> buscarPedidoPorClienteId(@PathVariable Long ClienteId) {
        return ResponseEntity.ok().body(pedidoService.buscarPedidoPorClienteId(ClienteId));
    }

    @PostMapping
    public ResponseEntity<PedidoResponseDTO> cadastrarPedido(@RequestBody @Valid PedidoRequestDTO pedido){
        PedidoResponseDTO response = pedidoService.cadastrarPedido(pedido);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removerPedido(@PathVariable Long id) {
        pedidoService.removerPedido(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> atualizarPedido(@RequestBody @Valid PedidoRequestDTO pedido, @PathVariable Long id){
        return ResponseEntity.ok().body(pedidoService.atualizarPedido(pedido, id));
    }



}
