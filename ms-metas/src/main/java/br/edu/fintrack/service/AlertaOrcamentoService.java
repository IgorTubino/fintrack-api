package br.edu.fintrack.service;

import br.edu.fintrack.messaging.TransacaoEvento;
import br.edu.fintrack.entity.Orcamento;
import br.edu.fintrack.repository.OrcamentoRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import org.jboss.logging.Logger;

import java.math.BigDecimal;
import java.math.RoundingMode;

@ApplicationScoped
public class AlertaOrcamentoService {

    private static final Logger LOG =
        Logger.getLogger(AlertaOrcamentoService.class);

    @Inject
    OrcamentoRepository repository;

    @Transactional
    public void verificar(TransacaoEvento evento) {

        if (!"DESPESA".equals(evento.tipo())) {
            return;
        }

        Orcamento orcamento = repository.buscarPorCategoria(
            evento.usuarioId(),
            evento.categoriaId()
        );

        if (orcamento == null) {
            return;
        }

        BigDecimal totalGasto = evento.totalMensalCategoria();

        BigDecimal limiteMensal = orcamento.limiteMensal;

        BigDecimal percentual = totalGasto
            .multiply(BigDecimal.valueOf(100))
            .divide(limiteMensal, 2, RoundingMode.HALF_UP);

        if (percentual.compareTo(BigDecimal.valueOf(100)) > 0) {

            LOG.warnf(
                "ORCAMENTO ULTRAPASSADO: usuario=%s, categoria=%d, gasto=R$ %s, limite=R$ %s, percentual=%s%%",
                evento.usuarioId(),
                evento.categoriaId(),
                totalGasto,
                limiteMensal,
                percentual
            );

        } else if (percentual.compareTo(BigDecimal.valueOf(80)) >= 0) {

            LOG.warnf(
                "ATENCAO: usuario=%s, categoria=%d, gasto=R$ %s, limite=R$ %s, percentual=%s%%",
                evento.usuarioId(),
                evento.categoriaId(),
                totalGasto,
                limiteMensal,
                percentual
            );

        } else {

            LOG.infof(
                "Orcamento normal: categoria=%d, percentual=%s%%",
                evento.categoriaId(),
                percentual
            );
        }
    }
}