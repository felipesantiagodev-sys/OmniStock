package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.MovimentoCaixa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MovimentoCaixaRepository extends JpaRepository<MovimentoCaixa, Long> {
    List<MovimentoCaixa> findByCaixaId(Long caixaId);
}
