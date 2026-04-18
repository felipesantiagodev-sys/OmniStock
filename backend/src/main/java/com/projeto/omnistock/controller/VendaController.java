package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.ItemVendaDTO;
import com.projeto.omnistock.dto.VendaDTO;
import com.projeto.omnistock.service.VendaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendas")
public class VendaController {

    private final VendaService service;

    public VendaController(VendaService service) {
        this.service = service;
    }

    @GetMapping
    public List<VendaDTO> listar(@RequestParam(required = false) String status) {
        return service.listar(status);
    }

    @GetMapping("/{id}")
    public VendaDTO buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<VendaDTO> criar(@RequestBody VendaDTO dto) {
        return ResponseEntity.status(201).body(service.criar(dto));
    }

    @PutMapping("/{id}/cancelar")
    public VendaDTO cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }

    @GetMapping("/{id}/itens")
    public List<ItemVendaDTO> listarItens(@PathVariable Long id) {
        return service.listarItens(id);
    }

    @PostMapping("/{id}/itens")
    public ResponseEntity<ItemVendaDTO> adicionarItem(@PathVariable Long id,
                                                       @RequestBody ItemVendaDTO dto) {
        return ResponseEntity.status(201).body(service.adicionarItem(id, dto));
    }
}
