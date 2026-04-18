package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.MovimentoEstoque;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MovimentoEstoqueRepository extends JpaRepository<MovimentoEstoque, Long> {
    List<MovimentoEstoque> findByProdutoId(Long produtoId);
}
