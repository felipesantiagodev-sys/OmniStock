package com.projeto.omnistock.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record MovimentoCaixaDTO(Long id, Long caixaId, String tipo, BigDecimal valor, LocalDateTime data) {}
