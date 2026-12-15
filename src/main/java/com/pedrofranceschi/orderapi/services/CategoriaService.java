package com.pedrofranceschi.orderapi.services;

import com.pedrofranceschi.orderapi.dto.CategoriaRequestDTO;
import com.pedrofranceschi.orderapi.dto.CategoriaResponseDTO;
import com.pedrofranceschi.orderapi.entities.Categoria;
import com.pedrofranceschi.orderapi.exceptions.BusinessException;
import com.pedrofranceschi.orderapi.exceptions.DuplicateResourceException;
import com.pedrofranceschi.orderapi.exceptions.ResourceNotFoundException;
import com.pedrofranceschi.orderapi.repositories.CategoriaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public List<CategoriaResponseDTO> buscarTodasCategorias() {
        return categoriaRepository.findAll()
                .stream()
                .map(this::coneverterEntidadeCategoriaParaCategoriaResponseDTO)
                .toList();
    }

    public Categoria buscarPorCategoriaId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria não encontrada com o id: " + id));
    }

    public CategoriaResponseDTO buscarPorId(Long id) {
        return coneverterEntidadeCategoriaParaCategoriaResponseDTO(buscarPorCategoriaId(id));
    }

    public CategoriaResponseDTO buscarCategoriaPorNome(String nome) {
        Categoria categoria = categoriaRepository.findByNomeIgnoreCase(nome)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria não encontrada com o nome: " + nome));

        return coneverterEntidadeCategoriaParaCategoriaResponseDTO(categoria);
    }

    @Transactional
    public CategoriaResponseDTO cadastrarCategoria(CategoriaRequestDTO dto) {
        validarNomeDisponivel(dto.getNome());
        Categoria categoria = Categoria.builder()
                .nome(dto.getNome().trim())
                .build();
        return coneverterEntidadeCategoriaParaCategoriaResponseDTO(salvarCategoria(categoria));
    }

    @Transactional
    public CategoriaResponseDTO atualizarCategoria(Long id, CategoriaRequestDTO dto) {
        Categoria categoria = buscarPorCategoriaId(id);
        validarNomeDisponivelParaEdicao(dto.getNome(), id);
        categoria.setNome(dto.getNome().trim());
        return coneverterEntidadeCategoriaParaCategoriaResponseDTO(salvarCategoria(categoria));
    }

    @Transactional
    public void removerCategoria(Long id) {
        Categoria categoria = buscarPorCategoriaId(id);
        if (!categoria.getProdutos().isEmpty()) {
            throw new BusinessException(
                    "Não é possível excluir uma categoria vinculada a produtos.");
        }
        categoriaRepository.delete(categoria);
    }

    private Categoria salvarCategoria(Categoria categoria) {
        try {
            return categoriaRepository.saveAndFlush(categoria);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Já existe uma categoria com esse nome!");
        }
    }

    private CategoriaResponseDTO coneverterEntidadeCategoriaParaCategoriaResponseDTO(Categoria categoria) {
        return CategoriaResponseDTO.builder()
                .id(categoria.getId())
                .nome(categoria.getNome())
                .build();
    }

    private void validarNomeDisponivel(String nome) {
        if (categoriaRepository.existsByNomeIgnoreCase(nome.trim())) {
            throw new DuplicateResourceException(
                    "Já existe uma categoria cadastrada com esse nome.");
        }
    }

    private void validarNomeDisponivelParaEdicao(String nome, Long id) {
        if (categoriaRepository.existsByNomeIgnoreCaseAndIdNot(nome.trim(), id)) {
            throw new DuplicateResourceException(
                    "Já existe outra categoria cadastrada com esse nome.");
        }
    }
}