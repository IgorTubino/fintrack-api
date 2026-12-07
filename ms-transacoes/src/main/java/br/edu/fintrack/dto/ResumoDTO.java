package br.edu.fintrack.dto;

import java.math.BigDecimal;

public record ResumoDTO(
    BigDecimal totalReceitas,
    BigDecimal totalDespesas,
    BigDecimal saldo
) {}