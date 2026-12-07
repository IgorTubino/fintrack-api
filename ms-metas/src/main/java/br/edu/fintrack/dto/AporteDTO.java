package br.edu.fintrack.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record AporteDTO(

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 13, fraction = 2)
    BigDecimal valor

) {}