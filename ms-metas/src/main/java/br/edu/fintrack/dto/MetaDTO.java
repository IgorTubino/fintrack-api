package br.edu.fintrack.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MetaDTO(

    @NotBlank
    @Size(max = 100)
    String nome,

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 13, fraction = 2)
    BigDecimal valorObjetivo,

    @FutureOrPresent
    LocalDate prazo

) {}