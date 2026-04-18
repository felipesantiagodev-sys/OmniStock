package com.projeto.omnistock.dto;
import java.time.LocalDateTime;
public record MovimentoEstoqueDTO(Long id, Long produtoId, String produtoNome, String tipo, Integer quantidade, LocalDateTime data) {}
