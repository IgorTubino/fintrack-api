package br.edu.fintrack.messaging;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;

import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.jboss.logging.Logger;

@ApplicationScoped
public class TransacaoProducer {

    private static final Logger LOG =
        Logger.getLogger(TransacaoProducer.class);

    @Inject
    @Channel("transacoes-out")
    Emitter<TransacaoEvento> emitter;

    public void publicar(
            @Observes(
                during = TransactionPhase.AFTER_SUCCESS
            )
            TransacaoEvento evento) {

        emitter.send(evento)
            .whenComplete((resultado, erro) -> {

                if (erro != null) {
                    LOG.error(
                        "Erro ao publicar evento de transacao",
                        erro
                    );
                } else {
                    LOG.infof(
                        "Evento publicado: transacao %d",
                        evento.transacaoId()
                    );
                }
            });
    }
}