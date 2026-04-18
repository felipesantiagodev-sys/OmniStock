package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.Pagamento;
import com.projeto.omnistock.model.TipoPagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {
    List<Pagamento> findByVendaId(Long vendaId);
    List<Pagamento> findByTipo(TipoPagamento tipo);
}
