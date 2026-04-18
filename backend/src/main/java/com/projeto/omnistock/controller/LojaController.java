package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.LojaDTO;
import com.projeto.omnistock.service.LojaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loja")
public class LojaController {

    private final LojaService service;

    public LojaController(LojaService service) {
        this.service = service;
    }

    @GetMapping
    public LojaDTO buscar() {
        return service.buscar();
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public LojaDTO atualizar(@RequestBody LojaDTO dto) {
        return service.atualizar(dto);
    }
}
