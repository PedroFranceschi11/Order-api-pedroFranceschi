package com.pedrofranceschi.orderapi.services;

import com.pedrofranceschi.orderapi.dto.*;
import com.pedrofranceschi.orderapi.entities.Categoria;
import com.pedrofranceschi.orderapi.entities.Fornecedor;
import com.pedrofranceschi.orderapi.entities.Marca;
import com.pedrofranceschi.orderapi.entities.Produto;
import com.pedrofranceschi.orderapi.exceptions.BusinessException;
import com.pedrofranceschi.orderapi.exceptions.ResourceNotFoundException;
import com.pedrofranceschi.orderapi.repositories.ProdutoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final MarcaService marcaService;
    private final CategoriaService categoriaService;
    private final FornecedorService fornecedorService;

    public List<Produto> buscarTodosProdutos() {
        return produtoRepository.findAll();
    }

    public Produto buscarPorProdutoId(Long id) {
        return produtoRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o id: " +  id));
    }

    public List<Produto> buscarProdutosPorNome(String nome) {
        List<Produto> produtos = produtoRepository.findByNomeContainingIgnoreCase(nome);
        if (produtos.isEmpty()){
            throw new ResourceNotFoundException("Nenhum produto encontrado com o termo: " + nome);
        }
        return produtos;
    }

    public List<ProdutoResponseDTO> buscarProdutosPorCategoria(Long categoriaId) {
        var categoria = categoriaService.buscarPorCategoriaId(categoriaId);
        List<Produto> produtos = produtoRepository.findByCategoriasId(categoria.getId());
        if (produtos.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Nenhum produto encontrado para a categoria: " + categoria.getNome());
        }
        return produtos.stream()
                .map(this::converterEntidadeProdutoParaProdutoResponseDTO)
                .toList();
    }

    @Transactional
    public ProdutoResponseDTO cadastrarProduto(ProdutoRequestDTO dto) {
        var marca = marcaService.buscarMarcaPorId(dto.getMarcaID());
        var fornecedor = fornecedorService.buscarPorFornecedorId(dto.getFornecedorId());
        validarPrazoDeEntregaDoProduto(dto.getPrazoEntrega());
        var produto = converterProdutoRequestParaEntidade(dto, marca, fornecedor);
        produto = salvarProduto(produto);
        return converterEntidadeProdutoParaProdutoResponseDTO(produto);
    }


    private Produto salvarProduto(Produto produto) {
        try {
            return produtoRepository.saveAndFlush(produto);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Já existe um produto com esse nome para este fornecedor!");
        }
    }

    @Transactional
    public ProdutoResponseDTO atualizarProduto(ProdutoRequestDTO requestDTO, Long id) {
        var produto = buscarPorProdutoId(id);
        atualizarDadosProduto(requestDTO, produto);
        return converterEntidadeProdutoParaProdutoResponseDTO(produto);
    }

    @Transactional
    public void removerProduto(Long id) {
        Produto produto = buscarPorProdutoId(id);
        produtoRepository.delete(produto);
    }

    private Set<Categoria> buscarCategoriaPorId(List<Long> categoriasIds) {
        return categoriasIds.stream()
                .map(categoriaService::buscarPorCategoriaId)
                .collect(Collectors.toSet());
    }

    private Produto converterProdutoRequestParaEntidade(ProdutoRequestDTO dto, Marca marca, Fornecedor fornecedor) {
        return Produto.builder()
                .nome(dto.getNome())
                .descricao(dto.getDescricao())
                .preco(dto.getPreco())
                .categorias(buscarCategoriaPorId(dto.getCategoriasIds()))
                .marca(marca)
                .fornecedor(fornecedor)
                .prazoEntrega(dto.getPrazoEntrega())
                .build();
    }

    private void validarPrazoDeEntregaDoProduto(LocalDate dataPrevistaEntrega) {
        LocalDate dataMinimaEntrega = LocalDate.now().plusDays(3);
        if (dataPrevistaEntrega.isBefore(dataMinimaEntrega)) {
            throw new BusinessException("A data prevista de entrega deve ser de no mínimo 3 dias a partir de hoje!");
        }
    }

    private ProdutoResponseDTO converterEntidadeProdutoParaProdutoResponseDTO(Produto produto) {
        return ProdutoResponseDTO.builder()
                .id(produto.getId())
                .nome(produto.getNome())
                .descricao(produto.getDescricao())
                .preco(produto.getPreco())
                .marca(new MarcaResponseDTO(produto.getMarca()))
                .categorias(
                        produto.getCategorias().stream()
                                .map(categoria -> new CategoriaResponseDTO(
                                        categoria.getId(),
                                        categoria.getNome())).toList()
                )
                .build();
    }

    private void atualizarDadosProduto(ProdutoRequestDTO dto, Produto produto) {
        produto.setNome(dto.getNome());
        produto.setDescricao(dto.getDescricao());
        produto.setPreco(dto.getPreco());
        produto.setMarca(marcaService.buscarMarcaPorId(dto.getMarcaID()));
        produto.setFornecedor(fornecedorService.buscarPorFornecedorId(dto.getFornecedorId()));
        produto.setPrazoEntrega(dto.getPrazoEntrega());
        produto.setCategorias(buscarCategoriaPorId(dto.getCategoriasIds()));
        validarPrazoDeEntregaDoProduto(dto.getPrazoEntrega());
    }
}
