package br.edu.fintrack.service;

import br.edu.fintrack.dto.TransacaoDTO;
import br.edu.fintrack.dto.ResumoDTO;

import br.edu.fintrack.entity.Transacao;
import br.edu.fintrack.entity.Categoria;
import br.edu.fintrack.entity.TipoTransacao;

import br.edu.fintrack.repository.TransacaoRepository;
import br.edu.fintrack.repository.CategoriaRepository;

import br.edu.fintrack.messaging.TransacaoEvento;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.BadRequestException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class TransacaoService {

    @Inject
    TransacaoRepository repository;

    @Inject
    CategoriaRepository categoriaRepository;

    @Inject
    Event<TransacaoEvento> eventos;

    @Transactional
    public Transacao cadastrar(
            TransacaoDTO dto, String usuarioId) {

        Categoria categoria = categoriaRepository.find(
            "id = ?1 and usuarioId = ?2",
            dto.categoriaId(), usuarioId
        ).firstResult();

        if (categoria == null) {
            throw new NotFoundException(
                "Categoria nao encontrada"
            );
        }

        if (categoria.tipo != dto.tipo()) {
            throw new BadRequestException(
                "Tipo da transacao diferente da categoria"
            );
        }

        Transacao transacao = new Transacao();

        transacao.descricao = dto.descricao();
        transacao.valor = dto.valor();
        transacao.tipo = dto.tipo();
        transacao.categoria = categoria;
        transacao.dataHora = LocalDateTime.now();
        transacao.usuarioId = usuarioId;

        repository.persistAndFlush(transacao);

        BigDecimal totalMensalCategoria =
            totalPorCategoria(usuarioId, categoria.id);

        eventos.fire(
            new TransacaoEvento(
                transacao.id,
                categoria.id,
                usuarioId,
                transacao.tipo.name(),
                transacao.valor,
                transacao.dataHora,
                totalMensalCategoria
            )
        );

        return transacao;
    }

    public List<Transacao> listar(String usuarioId) {
        return repository.buscarPorUsuario(usuarioId);
    }

    public ResumoDTO resumo(String usuarioId) {

        BigDecimal receitas = repository.somarPorTipo(
            usuarioId, TipoTransacao.RECEITA
        );

        BigDecimal despesas = repository.somarPorTipo(
            usuarioId, TipoTransacao.DESPESA
        );

        BigDecimal saldo = receitas.subtract(despesas);

        return new ResumoDTO(
            receitas,
            despesas,
            saldo
        );
    }

    public BigDecimal totalPorCategoria(
            String usuarioId, Long categoriaId) {

        return repository.somarPorCategoria(
            usuarioId, categoriaId
        );
    }
}