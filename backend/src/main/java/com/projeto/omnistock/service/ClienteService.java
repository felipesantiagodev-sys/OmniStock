package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.ClienteDTO;
import com.projeto.omnistock.model.Cliente;
import com.projeto.omnistock.repository.ClienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public List<ClienteDTO> listar(String busca) {
        List<Cliente> clientes = (busca != null && !busca.isBlank())
            ? repository.findByNomeContainingIgnoreCase(busca)
            : repository.findAll();
        return clientes.stream().map(this::toDTO).toList();
    }

    public ClienteDTO buscarPorId(Long id) {
        return repository.findById(id).map(this::toDTO)
            .orElseThrow(() -> new RuntimeException("Cliente não encontrado: " + id));
    }

    public ClienteDTO criar(ClienteDTO dto) {
        var c = new Cliente();
        aplicarDTO(c, dto);
        return toDTO(repository.save(c));
    }

    public ClienteDTO atualizar(Long id, ClienteDTO dto) {
        var c = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Cliente não encontrado: " + id));
        aplicarDTO(c, dto);
        return toDTO(repository.save(c));
    }

    public void deletar(Long id) {
        repository.deleteById(id);
    }

    private void aplicarDTO(Cliente c, ClienteDTO dto) {
        c.setNome(dto.nome());
        c.setCpf(dto.cpf());
        c.setTelefone(dto.telefone());
        c.setEmail(dto.email());
    }

    private ClienteDTO toDTO(Cliente c) {
        return new ClienteDTO(c.getId(), c.getNome(), c.getCpf(), c.getTelefone(), c.getEmail());
    }
}
