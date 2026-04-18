package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.CaixaDTO;
import com.projeto.omnistock.dto.MovimentoCaixaDTO;
import com.projeto.omnistock.model.*;
import com.projeto.omnistock.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CaixaService {

    private final CaixaRepository caixaRepository;
    private final MovimentoCaixaRepository movimentoRepository;
    private final UsuarioRepository usuarioRepository;

    public CaixaService(CaixaRepository caixaRepository,
                        MovimentoCaixaRepository movimentoRepository,
                        UsuarioRepository usuarioRepository) {
        this.caixaRepository = caixaRepository;
        this.movimentoRepository = movimentoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<CaixaDTO> listar() {
        return caixaRepository.findAll().stream().map(this::toDTO).toList();
    }

    public CaixaDTO abrir(CaixaDTO dto) {
        var caixa = new Caixa();
        if (dto.operadorLogin() != null)
            caixa.setOperador(usuarioRepository.findByLogin(dto.operadorLogin()).orElse(null));
        caixa.setValorInicial(dto.valorInicial() != null ? dto.valorInicial() : BigDecimal.ZERO);
        return toDTO(caixaRepository.save(caixa));
    }

    public CaixaDTO fechar(Long id) {
        var caixa = caixaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Caixa não encontrado: " + id));
        caixa.setFechamento(LocalDateTime.now());
        return toDTO(caixaRepository.save(caixa));
    }

    public List<MovimentoCaixaDTO> listarMovimentos(Long caixaId) {
        return movimentoRepository.findByCaixaId(caixaId).stream()
            .map(m -> new MovimentoCaixaDTO(m.getId(), caixaId,
                m.getTipo().name(), m.getValor(), m.getData()))
            .toList();
    }

    public MovimentoCaixaDTO adicionarMovimento(Long caixaId, MovimentoCaixaDTO dto) {
        var caixa = caixaRepository.findById(caixaId)
            .orElseThrow(() -> new RuntimeException("Caixa não encontrado: " + caixaId));
        var mov = new MovimentoCaixa();
        mov.setCaixa(caixa);
        mov.setTipo(TipoMovimentoCaixa.valueOf(dto.tipo()));
        mov.setValor(dto.valor());
        var saved = movimentoRepository.save(mov);
        return new MovimentoCaixaDTO(saved.getId(), caixaId,
            saved.getTipo().name(), saved.getValor(), saved.getData());
    }

    private CaixaDTO toDTO(Caixa c) {
        return new CaixaDTO(c.getId(), c.getAbertura(), c.getFechamento(),
            c.getOperador() != null ? c.getOperador().getLogin() : null,
            c.getValorInicial(), c.getValorFinal());
    }
}
