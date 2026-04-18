package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.MovimentoEstoqueDTO;
import com.projeto.omnistock.model.*;
import com.projeto.omnistock.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EstoqueService {

    private final MovimentoEstoqueRepository movimentoRepository;
    private final ProdutoRepository produtoRepository;

    public EstoqueService(MovimentoEstoqueRepository movimentoRepository,
                          ProdutoRepository produtoRepository) {
        this.movimentoRepository = movimentoRepository;
        this.produtoRepository = produtoRepository;
    }

    public List<MovimentoEstoqueDTO> listarMovimentos() {
        return movimentoRepository.findAll().stream()
            .map(m -> new MovimentoEstoqueDTO(m.getId(), m.getProduto().getId(),
                m.getProduto().getNome(), m.getTipo().name(), m.getQuantidade(), m.getData()))
            .toList();
    }

    @Transactional
    public MovimentoEstoqueDTO registrarEntrada(MovimentoEstoqueDTO dto) {
        var produto = produtoRepository.findById(dto.produtoId())
            .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + dto.produtoId()));
        produto.setEstoqueAtual(produto.getEstoqueAtual() + dto.quantidade());
        produtoRepository.save(produto);
        var mov = new MovimentoEstoque();
        mov.setProduto(produto);
        mov.setTipo(TipoMovimentoEstoque.ENTRADA);
        mov.setQuantidade(dto.quantidade());
        var saved = movimentoRepository.save(mov);
        return new MovimentoEstoqueDTO(saved.getId(), produto.getId(),
            produto.getNome(), saved.getTipo().name(), saved.getQuantidade(), saved.getData());
    }
}
