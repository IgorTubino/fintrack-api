package br.edu.fintrack.messaging;

import br.edu.fintrack.service.AlertaOrcamentoService;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.jboss.logging.Logger;

import io.smallrye.reactive.messaging.annotations.Blocking;
import io.vertx.core.json.JsonObject;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@ApplicationScoped
public class TransacaoConsumer {

    private static final Logger LOG =
        Logger.getLogger(TransacaoConsumer.class);

    @Inject
    AlertaOrcamentoService alertaService;

    @Incoming("transacoes-in")
    @Blocking
    public void consumir(JsonObject mensagem) {

        TransacaoEvento evento = new TransacaoEvento(
            mensagem.getLong("transacaoId"),
            mensagem.getLong("categoriaId"),
            mensagem.getString("usuarioId"),
            mensagem.getString("tipo"),
            new BigDecimal(
                mensagem.getValue("valor").toString()
            ),
            LocalDateTime.parse(
                mensagem.getString("dataHora")
            ),
            new BigDecimal(
                mensagem.getValue("totalMensalCategoria").toString()
            )
        );

        LOG.infof(
            "Evento recebido: transacao=%d, categoria=%d, tipo=%s, valor=%s, usuario=%s",
            evento.transacaoId(),
            evento.categoriaId(),
            evento.tipo(),
            evento.valor(),
            evento.usuarioId()
        );

        LOG.infof(
            "Total mensal da categoria %d: R$ %s",
            evento.categoriaId(),
            evento.totalMensalCategoria()
        );

        alertaService.verificar(evento);
    }
}