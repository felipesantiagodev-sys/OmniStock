package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.ProdutoDTO;
import com.projeto.omnistock.model.Produto;
import com.projeto.omnistock.repository.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    public List<ProdutoDTO> listar(String busca) {
        List<Produto> produtos = (busca != null && !busca.isBlank())
            ? repository.findByNomeContainingIgnoreCase(busca)
            : repository.findAll();
        return produtos.stream().map(this::toDTO).toList();
    }

    public ProdutoDTO buscarPorId(Long id) {
        return repository.findById(id).map(this::toDTO)
            .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + id));
    }

    public ProdutoDTO criar(ProdutoDTO dto) {
        var produto = new Produto();
        aplicarDTO(produto, dto);
        return toDTO(repository.save(produto));
    }

    public ProdutoDTO atualizar(Long id, ProdutoDTO dto) {
        var produto = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + id));
        aplicarDTO(produto, dto);
        return toDTO(repository.save(produto));
    }

    public void deletar(Long id) {
        repository.deleteById(id);
    }

    private void aplicarDTO(Produto p, ProdutoDTO dto) {
        p.setNome(dto.nome());
        p.setCodigo(dto.codigo());
        p.setPrecoCusto(dto.precoCusto());
        p.setPrecoVenda(dto.precoVenda());
        p.setEstoqueAtual(dto.estoqueAtual() != null ? dto.estoqueAtual() : 0);
        p.setEstoqueMinimo(dto.estoqueMinimo() != null ? dto.estoqueMinimo() : 0);
    }

    private ProdutoDTO toDTO(Produto p) {
        return new ProdutoDTO(p.getId(), p.getNome(), p.getCodigo(),
            p.getPrecoCusto(), p.getPrecoVenda(), p.getEstoqueAtual(), p.getEstoqueMinimo());
    }
}
