package com.pedrofranceschi.orderapi.services;

import com.pedrofranceschi.orderapi.dto.MarcaRequestDTO;
import com.pedrofranceschi.orderapi.dto.MarcaResponseDTO;
import com.pedrofranceschi.orderapi.entities.Marca;
import com.pedrofranceschi.orderapi.exceptions.BusinessException;
import com.pedrofranceschi.orderapi.exceptions.DuplicateResourceException;
import com.pedrofranceschi.orderapi.exceptions.ResourceNotFoundException;
import com.pedrofranceschi.orderapi.repositories.MarcaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MarcaService {

    private final MarcaRepository marcaRepository;

    public List<Marca> buscarTodasMarcas() {
        return marcaRepository.findAll();
    }

    public Marca buscarMarcaPorId(Long id) {
        return marcaRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Marca não encontrada com o id: " + id));
    }

    public List<Marca> buscarMarcaPorNome(String nome) {
        List<Marca> marcas = marcaRepository.findByNomeContainingIgnoreCase(nome);
        if(marcas.isEmpty()){
            throw new ResourceNotFoundException("Marca não encontrada com o termo: " + nome);
        }
        return marcas;
    }

    @Transactional
    public MarcaResponseDTO cadastrarMarca(MarcaRequestDTO dto) {
        Marca marca = new Marca();
        marca.setNome(dto.getNome());
        validarNomeDisponivel(marca.getNome());
        marca = salvarMarca(marca);
        return new MarcaResponseDTO(marca);
    }

    private Marca salvarMarca(Marca marca) {
        try {
            return marcaRepository.saveAndFlush(marca);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Já existe uma marca com esse nome!");
        }
    }

    private void validarNomeDisponivel(String nome){
        if(marcaRepository.existsByNome(nome)){
            throw new DuplicateResourceException("Nome ja registrado em marca.");
        }
    }

    private void validarNomeValidoPorId(String nome, Long marca){
        if(marcaRepository.existsByNomeAndIdNot(nome, marca)){
            throw new DuplicateResourceException("Nome ja registrado em marca, com id diferente.");
        }
    }

    @Transactional
    public MarcaResponseDTO atualizarEntidade(MarcaRequestDTO marcaRequestDTO, Long id) {
        Marca marca = buscarMarcaPorId(id);
        validarNomeValidoPorId(marcaRequestDTO.getNome(), marca.getId());
        marca.setNome(marcaRequestDTO.getNome());
        return new MarcaResponseDTO(marca);
    }

    @Transactional
    public void removerMarca(Long id) {
        Marca marca = buscarMarcaPorId(id);
        marcaRepository.delete(marca);
    }
}
