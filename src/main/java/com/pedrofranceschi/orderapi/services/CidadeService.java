package com.pedrofranceschi.orderapi.services;

import com.pedrofranceschi.orderapi.dto.CidadeRequestDTO;
import com.pedrofranceschi.orderapi.dto.CidadeResponseDTO;
import com.pedrofranceschi.orderapi.dto.EstadoResponseDTO;
import com.pedrofranceschi.orderapi.entities.Cidade;
import com.pedrofranceschi.orderapi.entities.Estado;
import com.pedrofranceschi.orderapi.exceptions.BusinessException;
import com.pedrofranceschi.orderapi.exceptions.DuplicateResourceException;
import com.pedrofranceschi.orderapi.exceptions.ResourceNotFoundException;
import com.pedrofranceschi.orderapi.repositories.CidadeRepository;
import com.pedrofranceschi.orderapi.repositories.ClienteRepository;
import com.pedrofranceschi.orderapi.repositories.EstadoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CidadeService {

    private final CidadeRepository cidadeRepository;
    private final EstadoRepository estadoRepository;
    private final EstadoService estadoService;
    private final ClienteRepository clienteRepository;

    public List<Cidade> buscarTodasCidades() {
        return cidadeRepository.findAll();

    }

    public Cidade buscarCidadePorId(Long id) {
        return cidadeRepository.findById(id).
               orElseThrow(() ->new ResourceNotFoundException("Cidade não encontrada com o id: " + id));
    }

    public List<Cidade> buscarCidadePorEstadoId(Long estadoId) {
        List<Cidade> cidades = cidadeRepository.findByEstadoId(estadoId);
        if(cidades.isEmpty()){
            throw new ResourceNotFoundException("Estado não encontrado com o Estado Id: " + estadoId);
        }
        return cidades;
    }

    @Transactional
    public CidadeResponseDTO cadastrarCidade(CidadeRequestDTO dto){
        var estado = estadoService.buscarEstadoPorId(dto.getEstadoID());
        validarNomeDisponivel(dto.getNome(), estado.getId());
        Cidade cidade = converterEntidadeParaCidadeRequestDTO(dto, estado);
        cidade = salvarCidade(cidade);
        return converterEntidadeCidadeParaCidadeResponseDTO(cidade);
    }


    private Cidade salvarCidade(Cidade cidade) {
        try {
            return cidadeRepository.saveAndFlush(cidade);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Já existe uma cidade com esse nome neste estado!");
        }
    }

    private void atualizarDadosCidade(CidadeRequestDTO cidadeRequestDTO, Cidade cidade){
        cidade.setNome(cidadeRequestDTO.getNome());
        Estado estado = estadoRepository.findById(cidadeRequestDTO.getEstadoID())
                .orElseThrow(() -> new ResourceNotFoundException("Estado não encontrado com o id: " + cidadeRequestDTO.getEstadoID()));
        cidade.setEstado(estado);

    }

    private Cidade converterEntidadeParaCidadeRequestDTO(CidadeRequestDTO cidadeRequestDTO, Estado estado){
        return Cidade.builder()
                .nome(cidadeRequestDTO.getNome())
                .estado(estado)
                .build();
    }

    private CidadeResponseDTO converterEntidadeCidadeParaCidadeResponseDTO(Cidade cidade){
        return CidadeResponseDTO.builder()
                .id(cidade.getId())
                .nome(cidade.getNome())
                .estado(new EstadoResponseDTO(cidade.getEstado()))
                .build();
    }

    private CidadeResponseDTO toCidadeDTO(Cidade cidade) {
        return new CidadeResponseDTO(cidade);
    }

    private void validarNomeDisponivel(String nome, Long estadoId) {
        if (cidadeRepository.existsByNomeAndEstadoId(nome, estadoId)) {
            throw new DuplicateResourceException("Já existe uma cidade com este nome neste estado.");
        }
    }

    private void validarNomeValidoComNomeNoEstado(String nome, Long estadoId, Long id){
        if(cidadeRepository.existsByNomeAndEstadoIdAndIdNot(nome, id, estadoId)){
            throw new DuplicateResourceException("Ja existe outra cidade com este nome no mesmo estado");
        }

    }

    @Transactional
    public CidadeResponseDTO atualizarCidade(CidadeRequestDTO dto, Long id) {
        var cidade = buscarCidadePorId(id);
        validarNomeValidoComNomeNoEstado(dto.getNome(), dto.getEstadoID(), cidade.getId());
        atualizarDadosCidade(dto, cidade);
        return toCidadeDTO(cidade);
    }

    @Transactional
    public void removerCidade(Long id) {
        Cidade cidade = buscarCidadePorId(id);
        cidadeRepository.delete(cidade);
    }

}
