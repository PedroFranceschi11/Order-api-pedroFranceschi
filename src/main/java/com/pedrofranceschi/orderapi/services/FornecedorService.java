package com.pedrofranceschi.orderapi.services;

import com.pedrofranceschi.orderapi.dto.CidadeResponseDTO;
import com.pedrofranceschi.orderapi.dto.FornecedorRequestDTO;
import com.pedrofranceschi.orderapi.dto.FornecedorResponseDTO;
import com.pedrofranceschi.orderapi.entities.Cidade;
import com.pedrofranceschi.orderapi.entities.Fornecedor;
import com.pedrofranceschi.orderapi.exceptions.BusinessException;
import com.pedrofranceschi.orderapi.exceptions.DuplicateResourceException;
import com.pedrofranceschi.orderapi.exceptions.ResourceNotFoundException;
import com.pedrofranceschi.orderapi.repositories.CidadeRepository;
import com.pedrofranceschi.orderapi.repositories.ClienteRepository;
import com.pedrofranceschi.orderapi.repositories.FornecedorRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FornecedorService {

    private final FornecedorRepository fornecedorRepository;
    private final CidadeRepository cidadeRepository;
    private final CidadeService cidadeService;
    private final ClienteRepository clienteRepository;


    public List<Fornecedor> buscarTodosFornecedores() {
        return fornecedorRepository.findAll();

    }

    public Fornecedor buscarPorFornecedorId(Long Id) {
        return fornecedorRepository.findById(Id)
                .orElseThrow(() -> new ResourceNotFoundException("Fornecedor não encontrado com o id: " + Id));
    }

    public List<Fornecedor> buscarFornecedorPorNome(String nome) {
        List<Fornecedor> fornecedores = fornecedorRepository.findByNomeContainingIgnoreCase(nome);
        if(fornecedores.isEmpty()){
            throw new ResourceNotFoundException("Fornecedor não encontrado com o termo: " + nome);
        }
        return fornecedores;

    }

    @Transactional
    public FornecedorResponseDTO cadastrarFornecedor(FornecedorRequestDTO dto) {
       var cidade = cidadeService.buscarCidadePorId(dto.getCidadeID());
       validarCNPJDisponivelDeFornecedor(dto.getCNPJ());
       validarCNPJCliente(dto.getCNPJ());
       validarContatoDisponivel(dto.getContato());
       var fornecedor = converterFornecedorRequestParaEntidade(dto, cidade);
       fornecedor = salvarFornecedor(fornecedor);
       return converterEntidadeFornecedorParaFornecedorResponseDTO(fornecedor);
    }

    private Fornecedor salvarFornecedor(Fornecedor fornecedor) {
        try {
            return fornecedorRepository.saveAndFlush(fornecedor);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Já existe um fornecedor com esses dados!");
        }
    }

    @Transactional
    public FornecedorResponseDTO atualizarFornecedor(FornecedorRequestDTO dto, Long id) {
        Fornecedor fornecedor = buscarPorFornecedorId(id);
        validarFornecedorDisponivelCNPJValido(dto.getCNPJ(), fornecedor.getId());
        validarCNPJCliente(dto.getCNPJ());
        atualizarDadosDoFornecedor(dto, fornecedor);
        return converterFornecedorParaResponseDTO(fornecedor);
    }

    @Transactional
    public void removerFornecedor(Long id) {
        Fornecedor fornecedor = buscarPorFornecedorId(id);
        fornecedorRepository.delete(fornecedor);
    }

    private void validarFornecedorDisponivelCNPJValido(String CNPJ, Long fornecedorId){
        if(fornecedorRepository.existsByCNPJAndIdNot(CNPJ, fornecedorId)){
            throw new DuplicateResourceException("Cnpj ja vinculado a outro fornecedor.");
        }
    }

    private void validarCNPJCliente(String CNPJ) {
        if (clienteRepository.existsByCNPJ(CNPJ)) {
            throw new DuplicateResourceException(
                    "CNPJ já vinculado a um cliente."
            );
        }
    }

    private void validarCNPJDisponivelDeFornecedor(String CNPJ){
        if(fornecedorRepository.existsByCNPJ(CNPJ)){
            throw new DuplicateResourceException("CNPJ ja vinculado a um fornecedor.");
        }
    }

    private void validarContatoDisponivel(String contato){
        if(fornecedorRepository.existsByContato(contato)){
            throw new DuplicateResourceException("Contato ja vinculado a um fornecedor.");
        }
    }

    private Fornecedor converterFornecedorRequestParaEntidade(FornecedorRequestDTO fornecedorRequestDTO, Cidade cidade) {
        return Fornecedor.builder()
                .nome(fornecedorRequestDTO.getNome())
                .contato(fornecedorRequestDTO.getContato())
                .CNPJ(fornecedorRequestDTO.getCNPJ())
                .cidade(cidade)
                .build();

    }

    private FornecedorResponseDTO converterEntidadeFornecedorParaFornecedorResponseDTO(Fornecedor fornecedor) {
        return FornecedorResponseDTO.builder()
                .nome(fornecedor.getNome())
                .CNPJ(fornecedor.getCNPJ())
                .contato(fornecedor.getContato())
                .cidade(new CidadeResponseDTO(fornecedor.getCidade()))
                .build();

    }

    private FornecedorResponseDTO converterFornecedorParaResponseDTO(Fornecedor fornecedor) {
        return new FornecedorResponseDTO(fornecedor);
    }

    private void atualizarDadosDoFornecedor(FornecedorRequestDTO fornecedorRequestDTO, Fornecedor fornecedor) {
        fornecedor.setNome(fornecedorRequestDTO.getNome());
        fornecedor.setContato(fornecedorRequestDTO.getContato());
        Cidade cidade = cidadeRepository.findById(fornecedorRequestDTO.getCidadeID())
                .orElseThrow(() -> new ResourceNotFoundException("Cidade não encontrada com o id: " + fornecedorRequestDTO.getCidadeID()));
        fornecedor.setCidade(cidade);
    }
}
