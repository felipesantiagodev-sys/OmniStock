package com.projeto.omnistock.dto;
import java.math.BigDecimal;
public record ItemVendaDTO(Long id, Long produtoId, String produtoNome,
                           Integer quantidade, BigDecimal precoUnitario) {}
