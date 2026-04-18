package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.CaixaDTO;
import com.projeto.omnistock.dto.MovimentoCaixaDTO;
import com.projeto.omnistock.service.CaixaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/caixa")
public class CaixaController {

    private final CaixaService service;

    public CaixaController(CaixaService service) {
        this.service = service;
    }

    @GetMapping
    public List<CaixaDTO> listar() {
        return service.listar();
    }

    @PostMapping
    public ResponseEntity<CaixaDTO> abrir(@RequestBody CaixaDTO dto) {
        return ResponseEntity.status(201).body(service.abrir(dto));
    }

    @PutMapping("/{id}/fechar")
    public CaixaDTO fechar(@PathVariable Long id) {
        return service.fechar(id);
    }

    @GetMapping("/{id}/movimentos")
    public List<MovimentoCaixaDTO> listarMovimentos(@PathVariable Long id) {
        return service.listarMovimentos(id);
    }

    @PostMapping("/{id}/movimentos")
    public ResponseEntity<MovimentoCaixaDTO> adicionarMovimento(
            @PathVariable Long id, @RequestBody MovimentoCaixaDTO dto) {
        return ResponseEntity.status(201).body(service.adicionarMovimento(id, dto));
    }
}
