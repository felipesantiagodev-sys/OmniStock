package com.projeto.omnistock.dto;
import java.math.BigDecimal;
public record FinanceiroResumoDTO(BigDecimal totalFaturado, BigDecimal totalLucro,
                                   Long totalVendas, BigDecimal ticketMedio) {}
