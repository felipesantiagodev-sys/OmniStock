package com.projeto.omnistock.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record VendaDTO(Long id, LocalDateTime data, String vendedorLogin,
                       Long clienteId, String clienteNome, String status,
                       BigDecimal total, BigDecimal lucroBruto) {}
