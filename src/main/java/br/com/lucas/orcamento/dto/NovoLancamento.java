package br.com.lucas.orcamento.dto;

import br.com.lucas.orcamento.model.TipoLancamento;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record NovoLancamento(
        @NotNull TipoLancamento tipo,
        @NotBlank @Size(max = 120) String descricao,
        @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2) BigDecimal valor,
        LocalDate data) {}
