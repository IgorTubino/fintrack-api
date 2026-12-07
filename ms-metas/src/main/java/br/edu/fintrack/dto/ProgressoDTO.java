package br.edu.fintrack.dto;

import br.edu.fintrack.entity.StatusMeta;
import java.math.BigDecimal;

public record ProgressoDTO(
    Long metaId,
    String nome,
    BigDecimal valorObjetivo,
    BigDecimal valorAtual,
    BigDecimal valorRestante,
    BigDecimal percentual,
    StatusMeta status
) {}