package com.projeto.omnistock.dto;
import java.math.BigDecimal;
public record ProdutoDTO(Long id, String nome, String codigo,
                         BigDecimal precoCusto, BigDecimal precoVenda,
                         Integer estoqueAtual, Integer estoqueMinimo) {}
