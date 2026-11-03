package com.pedrofranceschi.orderapi.services;

import com.pedrofranceschi.orderapi.dto.*;
import com.pedrofranceschi.orderapi.entities.Categoria;
import com.pedrofranceschi.orderapi.entities.Marca;
import com.pedrofranceschi.orderapi.entities.Produto;
import com.pedrofranceschi.orderapi.exceptions.ResourceNotFoundException;
import com.pedrofranceschi.orderapi.repositories.ProdutoRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final MarcaService marcaService;
    private final CategoriaService categoriaService;

    public List<Produto> findAll() {
        return produtoRepository.findAll();
    }

    public Produto findById(Long id) {
        return produtoRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o id: " +  id));
    }

    public List<Produto> findByNome(String nome) {
        List<Produto> produtos = produtoRepository.findByNomeContainingIgnoreCase(nome);
        if (produtos.isEmpty()){
            throw new ResourceNotFoundException("Nenhum produto encontrado com o termo: " + nome);
        }
        return produtos;
    }

    public List<ProdutoResponseDTO> findByCategoria(Long categoriaId) {
        var categoria = categoriaService.findById(categoriaId);
        List<Produto> produtos = produtoRepository.findByCategoriasId(categoria.getId());
        if (produtos.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Nenhum produto encontrado para a categoria: " + categoria.getNome());
        }
        return produtos.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional
    public ProdutoResponseDTO vincularEntidade(ProdutoRequestDTO dto) {
        var marca = marcaService.findById(dto.getMarcaID());
        var produto = toEntity(dto, marca);
        produto = save(produto);
        return toResponseDTO(produto);
    }


    private Produto save(Produto produto) {
        return produtoRepository.save(produto);
    }

    @Transactional
    public ProdutoResponseDTO update(ProdutoRequestDTO requestDTO, Long id) {
        var produto = findById(id);
        atualizarDadosProduto(requestDTO, produto);
        return toResponseDTO(produto);
    }

    @Transactional
    public void delete(Long id) {
        Produto produto = findById(id);
        produtoRepository.delete(produto);
    }

    private Set<Categoria> buscarCategorias(List<Long> categoriasIds) {
        return categoriasIds.stream()
                .map(categoriaService::findById)
                .collect(Collectors.toSet());
    }

    private Produto toEntity(ProdutoRequestDTO dto, Marca marca) {
        return Produto.builder()
                .nome(dto.getNome())
                .descricao(dto.getDescricao())
                .preco(dto.getPreco())
                .categorias(buscarCategorias(dto.getCategoriasIds()))
                .marca(marca)
                .build();
    }

    private ProdutoResponseDTO toResponseDTO(Produto produto) {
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
        produto.setMarca(marcaService.findById(dto.getMarcaID()));
        produto.setCategorias(buscarCategorias(dto.getCategoriasIds()));
    }
}
