package br.edu.fintrack.dto;

import br.edu.fintrack.entity.TipoTransacao;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TransacaoDTO(

    @NotBlank
    @Size(max = 255)
    String descricao,

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 13, fraction = 2)
    BigDecimal valor,

    @NotNull
    TipoTransacao tipo,

    @NotNull
    @Positive
    Long categoriaId

) {}