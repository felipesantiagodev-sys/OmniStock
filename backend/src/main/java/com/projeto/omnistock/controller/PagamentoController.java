package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.PagamentoDTO;
import com.projeto.omnistock.service.PagamentoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagamentos")
public class PagamentoController {

    private final PagamentoService service;

    public PagamentoController(PagamentoService service) {
        this.service = service;
    }

    @GetMapping
    public List<PagamentoDTO> listar() {
        return service.listar();
    }

    @PostMapping
    public ResponseEntity<PagamentoDTO> criar(@RequestBody PagamentoDTO dto) {
        return ResponseEntity.status(201).body(service.criar(dto));
    }
}
