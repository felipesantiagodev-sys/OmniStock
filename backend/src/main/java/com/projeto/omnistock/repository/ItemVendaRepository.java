package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.ItemVenda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ItemVendaRepository extends JpaRepository<ItemVenda, Long> {
    List<ItemVenda> findByVendaId(Long vendaId);
}
