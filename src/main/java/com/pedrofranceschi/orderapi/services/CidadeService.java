package com.pedrofranceschi.orderapi.services;

import com.pedrofranceschi.orderapi.dto.CidadeRequestDTO;
import com.pedrofranceschi.orderapi.dto.CidadeResponseDTO;
import com.pedrofranceschi.orderapi.dto.EstadoResponseDTO;
import com.pedrofranceschi.orderapi.entities.Cidade;
import com.pedrofranceschi.orderapi.entities.Estado;
import com.pedrofranceschi.orderapi.exceptions.DuplicateResourceException;
import com.pedrofranceschi.orderapi.exceptions.ResourceNotFoundException;
import com.pedrofranceschi.orderapi.repositories.CidadeRepository;
import com.pedrofranceschi.orderapi.repositories.ClienteRepository;
import com.pedrofranceschi.orderapi.repositories.EstadoRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CidadeService {

    private final CidadeRepository cidadeRepository;
    private final EstadoRepository estadoRepository;
    private final EstadoService estadoService;
    private final ClienteRepository clienteRepository;

    public List<Cidade> findAll() {
        return cidadeRepository.findAll();

    }

    public Cidade findById(Long id) {
        return cidadeRepository.findById(id).
               orElseThrow(() ->new ResourceNotFoundException("Cidade não encontrada com o id: " + id));
    }

    public List<Cidade> findByEstado(Long estadoId) {
        List<Cidade> cidades = cidadeRepository.findByEstadoId(estadoId);
        if(cidades.isEmpty()){
            throw new ResourceNotFoundException("Estado não encontrado com o Estado Id: " + estadoId);
        }
        return cidades;
    }

    @Transactional
    public CidadeResponseDTO vincularEntidade(CidadeRequestDTO dto){
        var estado = estadoService.findById(dto.getEstadoID());
        validarNomeDisponivel(dto.getNome(), estado.getId());
        Cidade cidade = toEntity(dto, estado);
        cidade = save(cidade);
        return toResponseDTO(cidade);
    }


    private Cidade save(Cidade cidade) {
        return cidadeRepository.save(cidade);
    }

    private void copyDtoToEntity(CidadeRequestDTO cidadeRequestDTO, Cidade cidade){
        cidade.setNome(cidadeRequestDTO.getNome());
        Estado estado = estadoRepository.findById(cidadeRequestDTO.getEstadoID())
                .orElseThrow(() -> new ResourceNotFoundException("Estado não encontrado com o id: " + cidadeRequestDTO.getEstadoID()));
        cidade.setEstado(estado);

    }

    private Cidade toEntity(CidadeRequestDTO cidadeRequestDTO, Estado estado){
        return Cidade.builder()
                .nome(cidadeRequestDTO.getNome())
                .estado(estado)
                .build();
    }

    private CidadeResponseDTO toResponseDTO(Cidade cidade){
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
    public CidadeResponseDTO update(CidadeRequestDTO dto, Long id) {
        var cidade = findById(id);
        validarNomeValidoComNomeNoEstado(dto.getNome(), dto.getEstadoID(), cidade.getId());
        copyDtoToEntity(dto, cidade);
        return toCidadeDTO(cidade);
    }

    @Transactional
    public void delete(Long id) {
        Cidade cidade = findById(id);
        cidadeRepository.delete(cidade);
    }

}
