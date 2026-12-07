package br.edu.fintrack.dto;

import java.math.BigDecimal;

public record SituacaoOrcamentoDTO(
    Long orcamentoId,
    Long categoriaId,
    BigDecimal limiteMensal,
    BigDecimal totalGasto,
    BigDecimal valorRestante,
    BigDecimal percentualUtilizado,
    String situacao
) {}