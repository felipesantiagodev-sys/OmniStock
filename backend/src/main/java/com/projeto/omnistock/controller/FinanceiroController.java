package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.FinanceiroResumoDTO;
import com.projeto.omnistock.service.FinanceiroService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/financeiro")
public class FinanceiroController {

    private final FinanceiroService service;

    public FinanceiroController(FinanceiroService service) {
        this.service = service;
    }

    @GetMapping("/resumo")
    @PreAuthorize("hasRole('ADMIN')")
    public FinanceiroResumoDTO resumo(
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now().getMonthValue()}") int mes,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now().getYear()}") int ano) {
        return service.resumo(mes, ano);
    }
}
