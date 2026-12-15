package com.pedrofranceschi.orderapi.services;

import com.pedrofranceschi.orderapi.entities.Estado;
import com.pedrofranceschi.orderapi.exceptions.ResourceNotFoundException;
import com.pedrofranceschi.orderapi.repositories.EstadoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EstadoService {

    private final EstadoRepository estadoRepository;

    public List<Estado> buscarTodosEstados() {
        return estadoRepository.findAll();
    }

    public Estado buscarEstadoPorId(Long id) {
        return estadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Estado não encontrado com o id: " + id));
    }

    public List<Estado> buscarEstadoPorNome(String nome){
        return estadoRepository.findByNomeContainingIgnoreCase(nome);
    }
}
