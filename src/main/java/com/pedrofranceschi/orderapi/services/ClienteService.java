package com.pedrofranceschi.orderapi.services;

import com.pedrofranceschi.orderapi.dto.*;
import com.pedrofranceschi.orderapi.entities.Cidade;
import com.pedrofranceschi.orderapi.entities.Cliente;
import com.pedrofranceschi.orderapi.exceptions.BusinessException;
import com.pedrofranceschi.orderapi.exceptions.DuplicateResourceException;
import com.pedrofranceschi.orderapi.exceptions.ResourceNotFoundException;

import com.pedrofranceschi.orderapi.repositories.ClienteRepository;
import com.pedrofranceschi.orderapi.repositories.FornecedorRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final CidadeService cidadeService;
    private final FornecedorRepository fornecedorRepository;

    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o id: " + id));
    }

    public List<Cliente> buscarTodosClientes() {
                return clienteRepository.findAll();
    }

    public List<Cliente> buscarClientePorNome(String nome) {
        List<Cliente> clientes = clienteRepository.findByNomeContainingIgnoreCase(nome);
        if(clientes.isEmpty()){
            throw new ResourceNotFoundException("Cliente não encontrado com o termo: " + nome);
        }
        return clientes;

    }

    @Transactional
    public ClienteResponseDTO cadastrarCliente(ClienteRequestDTO dto) {
        var cidade = cidadeService.buscarCidadePorId(dto.getCidadeID());
        validarCNPJDisponivel(dto.getCNPJ());
        validarCNPJFornecedor(dto.getCNPJ());
        validarContatoDisponivel(dto.getContato());
        Cliente cliente = converterClienteRequestParaEntidade(dto, cidade);
        cliente = salvarCliente(cliente);
        return converterEntidadeClienteParaClienteResponseDTO(cliente);
    }

    private Cliente salvarCliente(Cliente cliente) {
        try {
            return clienteRepository.saveAndFlush(cliente);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Já existe um cliente com esse CNPJ!");
        }
    }

    @Transactional
    public void removerCliente(Long id) {
        Cliente cliente = buscarPorId(id);
        clienteRepository.delete(cliente);
    }

    @Transactional
    public ClienteResponseDTO atualizarCliente(ClienteRequestDTO clienteRequestDTO, Long id) {
        Cliente cliente = buscarPorId(id);
        validarClienteDisponivelCNPJValido(cliente.getId(), clienteRequestDTO.getCNPJ());
        validarCNPJFornecedor(clienteRequestDTO.getCNPJ());
        validarContatoDisponivelParaEdicao(clienteRequestDTO.getContato(), cliente.getId());
        converterClienteRequestParaEntidade(clienteRequestDTO, cliente);
        cliente = salvarCliente(cliente);
        return toClienteDTO(cliente);
    }

    private void validarContatoDisponivelParaEdicao(String contato, Long clienteId) {
        if (clienteRepository.existsByContatoAndIdNot(contato, clienteId)) {
            throw new DuplicateResourceException("Contato já vinculado a outro cliente.");
        }
    }

    private void validarCNPJFornecedor(String CNPJ) {
        if (fornecedorRepository.existsByCNPJ(CNPJ)) {
            throw new DuplicateResourceException(
                    "CNPJ já vinculado a um fornecedor."
            );
        }
    }

    private void converterClienteRequestParaEntidade(ClienteRequestDTO clienteRequestDTO, Cliente cliente ) {
        cliente.setNome(clienteRequestDTO.getNome());
        cliente.setCNPJ(clienteRequestDTO.getCNPJ());
        cliente.setContato(clienteRequestDTO.getContato());
        Cidade cidade = cidadeService.buscarCidadePorId(clienteRequestDTO.getCidadeID());
        cliente.setCidade(cidade);
    }

    private void validarCNPJDisponivel(String CNPJ){
        if(clienteRepository.existsByCNPJ(CNPJ)){
            throw new DuplicateResourceException("CNPJ ja vinculado a um cliente.");
        }
    }

    private void validarClienteDisponivelCNPJValido(Long clienteId, String CNPJ){
        if(clienteRepository.existsByCNPJAndIdNot(CNPJ, clienteId)){
            throw new DuplicateResourceException("CNPJ ja vinculado a outro cliente.");
        }
    }

    private void validarContatoDisponivel(String contato){
        if(clienteRepository.existsByContato(contato)){
            throw new DuplicateResourceException("Contato ja vinculado a um cliente.");
        }
    }

    private ClienteResponseDTO converterEntidadeClienteParaClienteResponseDTO(Cliente cliente){
        return ClienteResponseDTO.builder()
                .id(cliente.getId())
                .nome(cliente.getNome())
                .CNPJ(cliente.getCNPJ())
                .contato(cliente.getContato())
                .cidade(new CidadeResponseDTO(cliente.getCidade()))
                .build();
    }

    private Cliente converterClienteRequestParaEntidade(ClienteRequestDTO clienteRequestDTO, Cidade cidade) {
        return Cliente.builder()
                .nome(clienteRequestDTO.getNome())
                .CNPJ(clienteRequestDTO.getCNPJ())
                .contato(clienteRequestDTO.getContato())
                .cidade(cidade)
                .build();
    }

    private ClienteResponseDTO toClienteDTO(Cliente cliente) {
        return new ClienteResponseDTO(cliente);
    }

}
