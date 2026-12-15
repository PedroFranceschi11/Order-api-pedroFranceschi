package com.pedrofranceschi.orderapi.services;

import com.pedrofranceschi.orderapi.dto.*;
import com.pedrofranceschi.orderapi.entities.Cliente;
import com.pedrofranceschi.orderapi.entities.ItemPedido;
import com.pedrofranceschi.orderapi.entities.Pedido;
import com.pedrofranceschi.orderapi.entities.Produto;
import com.pedrofranceschi.orderapi.entities.enums.StatusPedido;
import com.pedrofranceschi.orderapi.exceptions.BusinessException;
import com.pedrofranceschi.orderapi.exceptions.ResourceNotFoundException;
import com.pedrofranceschi.orderapi.repositories.PedidoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteService clienteService;
    private final ProdutoService produtoService;

    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com o id: " +id));
    }

    public List<Pedido> buscarTodosPedidos() {
        return pedidoRepository.findAll();
    }

    public List<Pedido> buscarPedidoPorClienteId(Long ClienteId) {
        return pedidoRepository.findByClienteId(ClienteId);

    }

    @Transactional
    public PedidoResponseDTO cadastrarPedido(PedidoRequestDTO requestDTO) {
        var cliente = clienteService.buscarPorId(requestDTO.getClienteId());
        Pedido pedido = converterPedidoRequestParaEntidadePedido(requestDTO, cliente);
        pedido = salvarPedido(pedido);
        return converterEntidadePedidoParaResponseDTO(pedido);
    }


    private Pedido salvarPedido(Pedido pedido){
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public PedidoResponseDTO atualizarPedido(PedidoRequestDTO pedidoRequestDTO, Long id) {
        Pedido pedido = buscarPorId(id);
        validarPedidoPendente(pedido);
        copiarParaEntidade(pedidoRequestDTO, pedido);
        pedido = salvarPedido(pedido);
        return converterEntidadePedidoParaResponseDTO(pedido);
    }

    @Transactional
    public void removerPedido(Long id) {
        Pedido pedido = buscarPorId(id);
        validarPedidoPendente(pedido);
        pedidoRepository.delete(pedido);
    }

    private void validarPedidoPendente(Pedido pedido) {
        if (pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new BusinessException(
                    "Somente pedidos pendentes podem ser alterados ou excluídos."
            );
        }
    }

    private Pedido converterPedidoRequestParaEntidadePedido(PedidoRequestDTO pedidoRequestDTO, Cliente cliente) {
        Pedido pedido = Pedido.builder()
                .data(LocalDateTime.now())
                .status(StatusPedido.PENDENTE)
                .cliente(cliente)
                .itens(new ArrayList<>())
                .build();
        preencherItens(pedidoRequestDTO, pedido);
        return pedido;
    }

    private void copiarParaEntidade(PedidoRequestDTO pedidoRequestDTO, Pedido pedido) {
        pedido.setCliente(clienteService.buscarPorId(pedidoRequestDTO.getClienteId()));
        preencherItens(pedidoRequestDTO, pedido);
    }

    private void preencherItens(PedidoRequestDTO pedidoRequestDTO, Pedido pedido) {
        pedido.getItens().clear();
        for (ItemPedidoRequestDTO itemDto : pedidoRequestDTO.getItens()) {
            Produto produto = produtoService.buscarPorProdutoId(itemDto.getProdutoId());
            ItemPedido item = new ItemPedido();
            item.setProduto(produto);
            item.setQuantidade(itemDto.getQuantidade());
            item.setPreco(produto.getPreco());
            item.setPedido(pedido);
            pedido.getItens().add(item);
        }
    }

    private PedidoResponseDTO converterEntidadePedidoParaResponseDTO(Pedido pedido) {
        return PedidoResponseDTO.builder()
                .id(pedido.getId())
                .data(pedido.getData())
                .status(pedido.getStatus())
                .cliente(new ClienteResponseDTO(pedido.getCliente()))
                .itens(pedido.getItens().stream()
                        .map(this::converterEntidadeItemPedidoParaResponseDTO)
                        .toList())
                .build();
    }

    private ItemPedidoResponseDTO converterEntidadeItemPedidoParaResponseDTO(ItemPedido item) {
        return ItemPedidoResponseDTO.builder()
                .produtoId(item.getProduto().getId())
                .nomeProduto(item.getProduto().getNome())
                .quantidade(item.getQuantidade())
                .precoUnitario(item.getPreco())
                .subTotal(item.getPreco().multiply(BigDecimal.valueOf(item.getQuantidade())))
                .build();
    }
}
