package com.projeto.omnistock.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record CaixaDTO(Long id, LocalDateTime abertura, LocalDateTime fechamento,
                       String operadorLogin, BigDecimal valorInicial, BigDecimal valorFinal) {}
