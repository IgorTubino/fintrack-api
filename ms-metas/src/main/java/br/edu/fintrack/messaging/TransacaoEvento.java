package br.edu.fintrack.messaging;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransacaoEvento(
    Long transacaoId,
    Long categoriaId,
    String usuarioId,
    String tipo,
    BigDecimal valor,
    LocalDateTime dataHora,
    BigDecimal totalMensalCategoria
) {
}