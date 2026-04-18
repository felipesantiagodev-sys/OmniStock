package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.MovimentoEstoqueDTO;
import com.projeto.omnistock.service.EstoqueService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/estoque")
public class EstoqueController {

    private final EstoqueService service;

    public EstoqueController(EstoqueService service) {
        this.service = service;
    }

    @GetMapping("/movimentos")
    public List<MovimentoEstoqueDTO> listar() {
        return service.listarMovimentos();
    }

    @PostMapping("/entrada")
    public ResponseEntity<MovimentoEstoqueDTO> entrada(@RequestBody MovimentoEstoqueDTO dto) {
        return ResponseEntity.status(201).body(service.registrarEntrada(dto));
    }
}
