package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.ItemVendaDTO;
import com.projeto.omnistock.dto.VendaDTO;
import com.projeto.omnistock.model.*;
import com.projeto.omnistock.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ItemVendaRepository itemVendaRepository;
    private final ProdutoRepository produtoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final MovimentoEstoqueRepository movimentoEstoqueRepository;

    public VendaService(VendaRepository vendaRepository,
                        ItemVendaRepository itemVendaRepository,
                        ProdutoRepository produtoRepository,
                        UsuarioRepository usuarioRepository,
                        ClienteRepository clienteRepository,
                        MovimentoEstoqueRepository movimentoEstoqueRepository) {
        this.vendaRepository = vendaRepository;
        this.itemVendaRepository = itemVendaRepository;
        this.produtoRepository = produtoRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.movimentoEstoqueRepository = movimentoEstoqueRepository;
    }

    public List<VendaDTO> listar(String status) {
        List<Venda> vendas = (status != null && !status.isBlank())
            ? vendaRepository.findByStatus(StatusVenda.valueOf(status.toUpperCase()))
            : vendaRepository.findAll();
        return vendas.stream().map(this::toDTO).toList();
    }

    public VendaDTO buscarPorId(Long id) {
        return vendaRepository.findById(id).map(this::toDTO)
            .orElseThrow(() -> new RuntimeException("Venda não encontrada: " + id));
    }

    public VendaDTO criar(VendaDTO dto) {
        var venda = new Venda();
        if (dto.vendedorLogin() != null)
            venda.setVendedor(usuarioRepository.findByLogin(dto.vendedorLogin()).orElse(null));
        if (dto.clienteId() != null)
            venda.setCliente(clienteRepository.findById(dto.clienteId()).orElse(null));
        venda.setStatus(dto.status() != null ? StatusVenda.valueOf(dto.status()) : StatusVenda.ABERTA);
        venda.setTotal(dto.total() != null ? dto.total() : BigDecimal.ZERO);
        venda.setLucroBruto(dto.lucroBruto() != null ? dto.lucroBruto() : BigDecimal.ZERO);
        return toDTO(vendaRepository.save(venda));
    }

    public VendaDTO cancelar(Long id) {
        var venda = vendaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Venda não encontrada: " + id));
        venda.setStatus(StatusVenda.CANCELADA);
        return toDTO(vendaRepository.save(venda));
    }

    public List<ItemVendaDTO> listarItens(Long vendaId) {
        return itemVendaRepository.findByVendaId(vendaId).stream()
            .map(i -> new ItemVendaDTO(i.getId(), i.getProduto().getId(),
                i.getProduto().getNome(), i.getQuantidade(), i.getPrecoUnitario()))
            .toList();
    }

    @Transactional
    public ItemVendaDTO adicionarItem(Long vendaId, ItemVendaDTO dto) {
        var venda = vendaRepository.findById(vendaId)
            .orElseThrow(() -> new RuntimeException("Venda não encontrada: " + vendaId));
        var produto = produtoRepository.findById(dto.produtoId())
            .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + dto.produtoId()));
        if (produto.getEstoqueAtual() < dto.quantidade()) {
            throw new RuntimeException("Estoque insuficiente para o produto: " + produto.getNome());
        }
        var item = new ItemVenda();
        item.setVenda(venda);
        item.setProduto(produto);
        item.setQuantidade(dto.quantidade());
        item.setPrecoUnitario(dto.precoUnitario());
        produto.setEstoqueAtual(produto.getEstoqueAtual() - dto.quantidade());
        produtoRepository.save(produto);
        var mov = new MovimentoEstoque();
        mov.setProduto(produto);
        mov.setTipo(TipoMovimentoEstoque.SAIDA);
        mov.setQuantidade(dto.quantidade());
        movimentoEstoqueRepository.save(mov);
        var saved = itemVendaRepository.save(item);
        return new ItemVendaDTO(saved.getId(), produto.getId(), produto.getNome(),
            saved.getQuantidade(), saved.getPrecoUnitario());
    }

    private VendaDTO toDTO(Venda v) {
        return new VendaDTO(v.getId(), v.getData(),
            v.getVendedor() != null ? v.getVendedor().getLogin() : null,
            v.getCliente() != null ? v.getCliente().getId() : null,
            v.getCliente() != null ? v.getCliente().getNome() : null,
            v.getStatus().name(), v.getTotal(), v.getLucroBruto());
    }
}
