package br.com.lucas.orcamento.service;

import br.com.lucas.orcamento.dto.*;
import br.com.lucas.orcamento.model.*;
import br.com.lucas.orcamento.repository.LancamentoRepository;
import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class OrcamentoService {
    private final LancamentoRepository repository;
    private final Validator validator;

    public OrcamentoService(LancamentoRepository repository, Validator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    @Transactional
    public Lancamento registrar(NovoLancamento dados) {
        var erros = validator.validate(dados);
        if (!erros.isEmpty()) throw new ConstraintViolationException(erros);
        LocalDate data = dados.data() == null
                ? LocalDate.now(ZoneId.of("America/Sao_Paulo")) : dados.data();
        return repository.save(new Lancamento(dados.tipo(), dados.descricao().trim(), dados.valor(), data));
    }

    @Transactional(readOnly = true)
    public List<Lancamento> listar() {
        return repository.findAllByOrderByDataDescIdDesc();
    }

    @Transactional(readOnly = true)
    public Resumo resumo() {
        BigDecimal receitas = new BigDecimal("0.00");
        BigDecimal despesas = new BigDecimal("0.00");
        for (Lancamento item : repository.findAll()) {
            if (item.getTipo() == TipoLancamento.RECEITA) receitas = receitas.add(item.getValor());
            else despesas = despesas.add(item.getValor());
        }
        return new Resumo(receitas, despesas, receitas.subtract(despesas));
    }
}
