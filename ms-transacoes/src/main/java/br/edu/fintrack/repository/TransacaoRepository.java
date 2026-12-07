package br.edu.fintrack.repository;

import br.edu.fintrack.entity.Transacao;
import br.edu.fintrack.entity.TipoTransacao;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class TransacaoRepository
        implements PanacheRepository<Transacao> {

    public List<Transacao> buscarPorUsuario(String usuarioId) {
        return list(
            "usuarioId = ?1 order by dataHora desc",
            usuarioId
        );
    }

    public BigDecimal somarPorTipo(
            String usuarioId, TipoTransacao tipo) {

        return list(
            "usuarioId = ?1 and tipo = ?2",
            usuarioId, tipo
        ).stream()
         .map(t -> t.valor)
         .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal somarPorCategoria(
            String usuarioId, Long categoriaId) {

        LocalDateTime inicio = LocalDateTime.now()
                .toLocalDate()
                .withDayOfMonth(1)
                .atStartOfDay();

        LocalDateTime fim = inicio.plusMonths(1);

        return list(
            "usuarioId = ?1 and categoria.id = ?2 "
            + "and tipo = ?3 and dataHora >= ?4 "
            + "and dataHora < ?5",
            usuarioId,
            categoriaId,
            TipoTransacao.DESPESA,
            inicio,
            fim
        ).stream()
         .map(t -> t.valor)
         .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}