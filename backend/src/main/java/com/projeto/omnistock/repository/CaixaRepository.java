package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.Caixa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CaixaRepository extends JpaRepository<Caixa, Long> {
    Optional<Caixa> findTopByFechamentoIsNullOrderByAberturaDesc();
}
