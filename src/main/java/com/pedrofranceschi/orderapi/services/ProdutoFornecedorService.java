package com.pedrofranceschi.orderapi.services;

import com.pedrofranceschi.orderapi.dto.ProdutoFornecedorRequestDTO;
import com.pedrofranceschi.orderapi.dto.ProdutoFornecedorResponseDTO;
import com.pedrofranceschi.orderapi.entities.Fornecedor;
import com.pedrofranceschi.orderapi.entities.Produto;
import com.pedrofranceschi.orderapi.entities.ProdutoFornecedor;
import com.pedrofranceschi.orderapi.exceptions.BusinessException;
import com.pedrofranceschi.orderapi.exceptions.DuplicateResourceException;
import com.pedrofranceschi.orderapi.exceptions.ResourceNotFoundException;
import com.pedrofranceschi.orderapi.repositories.ProdutoFornecedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProdutoFornecedorService {

    private final ProdutoFornecedorRepository produtoFornecedorRepository;
    private final FornecedorService fornecedorService;
    private final ProdutoService produtoService;

    public List<ProdutoFornecedorResponseDTO> findByFornecedorId(Long fornecedorId) {
        fornecedorService.findById(fornecedorId);
        return produtoFornecedorRepository.findByFornecedorId(fornecedorId).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public List<ProdutoFornecedorResponseDTO> findByProdutoId(Long produtoId) {
        produtoService.findById(produtoId);
        return produtoFornecedorRepository.findByProdutoId(produtoId).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public List<ProdutoFornecedorResponseDTO> findByNome(String nome) {
        List<ProdutoFornecedor> produtos = produtoFornecedorRepository.findByProdutoNomeContainingIgnoreCase(nome);
        if (produtos.isEmpty()) {
            throw new ResourceNotFoundException("Nenhum produto encontrado com o termo: " + nome);
        }
        return produtos.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional
    public ProdutoFornecedorResponseDTO vincularEntidade(ProdutoFornecedorRequestDTO requestDTO) {
        Produto produto = produtoService.findById(requestDTO.getProdutoId());
        Fornecedor fornecedor = fornecedorService.findById(requestDTO.getFornecedorId());
        validarVinculoNaoExiste(produto.getId(), fornecedor.getId());
        validarPrazoDeEntrega(requestDTO.getPrazoEntregaDias());
        ProdutoFornecedor produtoFornecedor = toEntity(produto, fornecedor, requestDTO.getPrazoEntregaDias());
        return toResponseDTO(produtoFornecedorRepository.save(produtoFornecedor));
    }

    @Transactional
    public ProdutoFornecedorResponseDTO update(Long id, ProdutoFornecedorRequestDTO requestDTO) {
        ProdutoFornecedor produtoFornecedor = produtoFornecedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vínculo não encontrado com o id: " + id));
        Produto produto = produtoService.findById(requestDTO.getProdutoId());
        Fornecedor fornecedor = fornecedorService.findById(requestDTO.getFornecedorId());
        validarVinculoNaoExisteAoAtualizar(produto.getId(), fornecedor.getId(), id);
        validarPrazoDeEntrega(requestDTO.getPrazoEntregaDias());
        validarVinculoNaoExiste(produto.getId(), fornecedor.getId());
        produtoFornecedor.setProduto(produto);
        produtoFornecedor.setFornecedor(fornecedor);
        produtoFornecedor.setDataPrevistaEntrega(requestDTO.getPrazoEntregaDias());
        return toResponseDTO(produtoFornecedorRepository.save(produtoFornecedor));
    }

    @Transactional
    public void delete(Long id) {
        ProdutoFornecedor produtoFornecedor = produtoFornecedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vínculo não encontrado com o id: " + id));
        produtoFornecedorRepository.delete(produtoFornecedor);
    }

    private void validarPrazoDeEntrega(LocalDate dataPrevistaEntrega) {
        LocalDate dataMinimaEntrega = LocalDate.now().plusDays(3);
        if (dataPrevistaEntrega.isBefore(dataMinimaEntrega)) {
            throw new BusinessException("A data prevista de entrega deve ser de no mínimo 3 dias a partir de hoje!");
        }
    }

    private void validarVinculoNaoExiste(Long produtoId, Long fornecedorId) {
        if (produtoFornecedorRepository.existsByProdutoIdAndFornecedorId(produtoId, fornecedorId)) {
            throw new DuplicateResourceException("Este produto já está vinculado a este fornecedor.");
        }
    }

    private void validarVinculoNaoExisteAoAtualizar(Long produtoId, Long fornecedorId, Long id) {
        if (produtoFornecedorRepository.existsByProdutoIdAndFornecedorIdAndIdNot(produtoId, fornecedorId, id)) {
            throw new DuplicateResourceException("Este produto já está vinculado a este fornecedor.");
        }
    }

    private ProdutoFornecedor toEntity(Produto produto, Fornecedor fornecedor, LocalDate dataPrevistaEntrega) {
        return ProdutoFornecedor.builder()
                .produto(produto)
                .fornecedor(fornecedor)
                .dataPrevistaEntrega(dataPrevistaEntrega)
                .build();
    }

    private ProdutoFornecedorResponseDTO toResponseDTO(ProdutoFornecedor produtoFornecedor) {
        return ProdutoFornecedorResponseDTO.builder()
                .fornecedorId(produtoFornecedor.getFornecedor().getId())
                .produtoId(produtoFornecedor.getProduto().getId())
                .nomeProduto(produtoFornecedor.getProduto().getNome())
                .contatoFornecedor(produtoFornecedor.getFornecedor().getContato())
                .build();
    }
}