package br.com.lucas.orcamento.repository;

import br.com.lucas.orcamento.model.Lancamento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LancamentoRepository extends JpaRepository<Lancamento, Long> {
    List<Lancamento> findAllByOrderByDataDescIdDesc();
}
