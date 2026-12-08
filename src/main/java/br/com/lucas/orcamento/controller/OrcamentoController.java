package br.com.lucas.orcamento.controller;

import br.com.lucas.orcamento.dto.*;
import br.com.lucas.orcamento.model.Lancamento;
import br.com.lucas.orcamento.service.OrcamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orcamento")
public class OrcamentoController {
    private final OrcamentoService service;

    public OrcamentoController(OrcamentoService service) {
        this.service = service;
    }

    @PostMapping("/lancamentos")
    @ResponseStatus(HttpStatus.CREATED)
    public Lancamento registrar(@Valid @RequestBody NovoLancamento dados) {
        return service.registrar(dados);
    }

    @GetMapping("/lancamentos")
    public List<Lancamento> listar() {
        return service.listar();
    }

    @GetMapping("/resumo")
    public Resumo resumo() {
        return service.resumo();
    }
}
