package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.MovimentoCaixaDTO;
import com.projeto.omnistock.repository.MovimentoCaixaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LivroCaixaService {

    private final MovimentoCaixaRepository repository;

    public LivroCaixaService(MovimentoCaixaRepository repository) {
        this.repository = repository;
    }

    public List<MovimentoCaixaDTO> extrato() {
        return repository.findAll().stream()
            .map(m -> new MovimentoCaixaDTO(m.getId(), m.getCaixa().getId(),
                m.getTipo().name(), m.getValor(), m.getData()))
            .toList();
    }
}
