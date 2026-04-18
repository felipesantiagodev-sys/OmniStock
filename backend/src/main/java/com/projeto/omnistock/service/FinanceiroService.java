package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.FinanceiroResumoDTO;
import com.projeto.omnistock.model.StatusVenda;
import com.projeto.omnistock.repository.VendaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FinanceiroService {

    private final VendaRepository vendaRepository;

    public FinanceiroService(VendaRepository vendaRepository) {
        this.vendaRepository = vendaRepository;
    }

    public FinanceiroResumoDTO resumo(Integer mes, Integer ano) {
        var inicio = LocalDateTime.of(ano, mes, 1, 0, 0);
        var fim = inicio.plusMonths(1);
        var vendas = vendaRepository.findByDataBetween(inicio, fim).stream()
            .filter(v -> v.getStatus() == StatusVenda.CONCLUIDA)
            .toList();
        BigDecimal totalFaturado = vendas.stream()
            .map(v -> v.getTotal()).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalLucro = vendas.stream()
            .map(v -> v.getLucroBruto()).reduce(BigDecimal.ZERO, BigDecimal::add);
        long totalVendas = vendas.size();
        BigDecimal ticketMedio = totalVendas > 0
            ? totalFaturado.divide(BigDecimal.valueOf(totalVendas), 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;
        return new FinanceiroResumoDTO(totalFaturado, totalLucro, totalVendas, ticketMedio);
    }
}
