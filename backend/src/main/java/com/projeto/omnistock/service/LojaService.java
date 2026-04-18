package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.LojaDTO;
import com.projeto.omnistock.repository.LojaRepository;
import org.springframework.stereotype.Service;

@Service
public class LojaService {

    private final LojaRepository repository;

    public LojaService(LojaRepository repository) {
        this.repository = repository;
    }

    public LojaDTO buscar() {
        var loja = repository.findAll().stream().findFirst()
            .orElseThrow(() -> new RuntimeException("Loja não configurada"));
        return new LojaDTO(loja.getId(), loja.getNome(), loja.getCnpj(),
            loja.getEndereco(), loja.getTelefone());
    }

    public LojaDTO atualizar(LojaDTO dto) {
        var loja = repository.findAll().stream().findFirst()
            .orElseThrow(() -> new RuntimeException("Loja não configurada"));
        loja.setNome(dto.nome());
        loja.setCnpj(dto.cnpj());
        loja.setEndereco(dto.endereco());
        loja.setTelefone(dto.telefone());
        var saved = repository.save(loja);
        return new LojaDTO(saved.getId(), saved.getNome(), saved.getCnpj(),
            saved.getEndereco(), saved.getTelefone());
    }
}
