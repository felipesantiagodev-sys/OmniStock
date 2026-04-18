package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.PagamentoDTO;
import com.projeto.omnistock.model.*;
import com.projeto.omnistock.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final VendaRepository vendaRepository;

    public PagamentoService(PagamentoRepository pagamentoRepository,
                             VendaRepository vendaRepository) {
        this.pagamentoRepository = pagamentoRepository;
        this.vendaRepository = vendaRepository;
    }

    public List<PagamentoDTO> listar() {
        return pagamentoRepository.findAll().stream().map(this::toDTO).toList();
    }

    public List<PagamentoDTO> listarPorVenda(Long vendaId) {
        return pagamentoRepository.findByVendaId(vendaId).stream().map(this::toDTO).toList();
    }

    public PagamentoDTO criar(PagamentoDTO dto) {
        var venda = vendaRepository.findById(dto.vendaId())
            .orElseThrow(() -> new RuntimeException("Venda não encontrada: " + dto.vendaId()));
        var p = new Pagamento();
        p.setVenda(venda);
        p.setTipo(TipoPagamento.valueOf(dto.tipo()));
        p.setValor(dto.valor());
        p.setParcelas(dto.parcelas() != null ? dto.parcelas() : 1);
        return toDTO(pagamentoRepository.save(p));
    }

    private PagamentoDTO toDTO(Pagamento p) {
        return new PagamentoDTO(p.getId(), p.getVenda().getId(),
            p.getTipo().name(), p.getValor(), p.getParcelas());
    }
}
