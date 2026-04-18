package com.projeto.omnistock.dto;
import java.math.BigDecimal;
public record PagamentoDTO(Long id, Long vendaId, String tipo, BigDecimal valor, Integer parcelas) {}
