package com.pedrofranceschi.orderapi.services;

import com.pedrofranceschi.orderapi.dto.CategoriaRequestDTO;
import com.pedrofranceschi.orderapi.dto.CategoriaResponseDTO;
import com.pedrofranceschi.orderapi.entities.Categoria;
import com.pedrofranceschi.orderapi.exceptions.BusinessException;
import com.pedrofranceschi.orderapi.exceptions.DuplicateResourceException;
import com.pedrofranceschi.orderapi.exceptions.ResourceNotFoundException;
import com.pedrofranceschi.orderapi.repositories.CategoriaRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public List<CategoriaResponseDTO> findAll() {
        return categoriaRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public Categoria findById(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria não encontrada com o id: " + id));
    }

    public CategoriaResponseDTO findByIdResponse(Long id) {
        return toResponseDTO(findById(id));
    }

    public CategoriaResponseDTO findByNome(String nome) {
        Categoria categoria = categoriaRepository.findByNomeIgnoreCase(nome)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria não encontrada com o nome: " + nome));

        return toResponseDTO(categoria);
    }

    @Transactional
    public CategoriaResponseDTO insert(CategoriaRequestDTO dto) {
        validarNomeDisponivel(dto.getNome());

        Categoria categoria = Categoria.builder()
                .nome(dto.getNome().trim())
                .build();

        return toResponseDTO(save(categoria));
    }

    @Transactional
    public CategoriaResponseDTO update(Long id, CategoriaRequestDTO dto) {
        Categoria categoria = findById(id);

        validarNomeDisponivelParaEdicao(dto.getNome(), id);

        categoria.setNome(dto.getNome().trim());

        return toResponseDTO(save(categoria));
    }

    @Transactional
    public void delete(Long id) {
        Categoria categoria = findById(id);
        if (!categoria.getProdutos().isEmpty()) {
            throw new BusinessException(
                    "Não é possível excluir uma categoria vinculada a produtos.");
        }
        categoriaRepository.delete(categoria);
    }

    private Categoria save(Categoria categoria) {
        return categoriaRepository.save(categoria);
    }

    private CategoriaResponseDTO toResponseDTO(Categoria categoria) {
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