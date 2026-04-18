package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.MovimentoCaixaDTO;
import com.projeto.omnistock.service.LivroCaixaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/livro-caixa")
public class LivroCaixaController {

    private final LivroCaixaService service;

    public LivroCaixaController(LivroCaixaService service) {
        this.service = service;
    }

    @GetMapping
    public List<MovimentoCaixaDTO> extrato() {
        return service.extrato();
    }
}
