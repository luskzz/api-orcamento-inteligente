package br.com.lucas.orcamento.ai;

import br.com.lucas.orcamento.dto.*;
import br.com.lucas.orcamento.model.*;
import br.com.lucas.orcamento.service.OrcamentoService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

@Component
public class OrcamentoTools {
    private final OrcamentoService service;

    public OrcamentoTools(OrcamentoService service) {
        this.service = service;
    }

    @Tool(description = "Registra uma receita ou despesa explicitamente solicitada, em reais, na data de hoje.")
    public Lancamento registrar(
            @ToolParam(description = "Tipo: RECEITA ou DESPESA") TipoLancamento tipo,
            @ToolParam(description = "Descrição do lançamento") String descricao,
            @ToolParam(description = "Valor positivo em reais, com até duas casas decimais") BigDecimal valor) {
        return service.registrar(new NovoLancamento(tipo, descricao, valor, null));
    }

    @Tool(description = "Consulta os lançamentos reais já armazenados no orçamento.")
    public List<Lancamento> listar() {
        return service.listar();
    }

    @Tool(description = "Consulta o total de receitas, despesas e o saldo real do orçamento.")
    public Resumo consultarResumo() {
        return service.resumo();
    }
}
