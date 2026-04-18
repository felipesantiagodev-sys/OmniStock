package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.StatusVenda;
import com.projeto.omnistock.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
public interface VendaRepository extends JpaRepository<Venda, Long> {
    List<Venda> findByStatus(StatusVenda status);
    List<Venda> findByDataBetween(LocalDateTime inicio, LocalDateTime fim);
}
