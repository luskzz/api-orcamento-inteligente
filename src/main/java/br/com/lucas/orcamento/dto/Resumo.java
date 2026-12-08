package br.com.lucas.orcamento.dto;

import java.math.BigDecimal;

public record Resumo(BigDecimal receitas, BigDecimal despesas, BigDecimal saldo) {}
