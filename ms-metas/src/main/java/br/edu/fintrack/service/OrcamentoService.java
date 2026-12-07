package br.edu.fintrack.service;

import br.edu.fintrack.client.TransacoesClient;
import br.edu.fintrack.dto.OrcamentoDTO;
import br.edu.fintrack.dto.SituacaoOrcamentoDTO;
import br.edu.fintrack.entity.Orcamento;
import br.edu.fintrack.repository.OrcamentoRepository;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@ApplicationScoped
public class OrcamentoService {

    @Inject
    OrcamentoRepository repository;

    @Inject
    @RestClient
    TransacoesClient transacoesClient;

    @Transactional
    public Orcamento cadastrar(
            OrcamentoDTO dto, String usuarioId) {

        boolean categoriaValida = transacoesClient
            .listarCategorias()
            .stream()
            .anyMatch(c ->
                c.id().equals(dto.categoriaId())
                && "DESPESA".equals(c.tipo())
                && usuarioId.equals(c.usuarioId())
            );

        if (!categoriaValida) {
            throw new BadRequestException(
                "Categoria de despesa invalida"
            );
        }

        Orcamento existente = repository
            .buscarPorCategoria(
                usuarioId, dto.categoriaId()
            );

        if (existente != null) {
            throw new BadRequestException(
                "Ja existe um orcamento para esta categoria"
            );
        }

        Orcamento orcamento = new Orcamento();

        orcamento.categoriaId = dto.categoriaId();
        orcamento.limiteMensal = dto.limiteMensal();
        orcamento.usuarioId = usuarioId;

        repository.persist(orcamento);

        return orcamento;
    }

    public List<Orcamento> listar(String usuarioId) {
        return repository.buscarPorUsuario(usuarioId);
    }

    public SituacaoOrcamentoDTO consultarSituacao(
            Long id, String usuarioId) {

        Orcamento orcamento = repository.find(
            "id = ?1 and usuarioId = ?2",
            id, usuarioId
        ).firstResult();

        if (orcamento == null) {
            throw new NotFoundException(
                "Orcamento nao encontrado"
            );
        }

        BigDecimal totalGasto = transacoesClient
            .totalPorCategoria(orcamento.categoriaId);

        BigDecimal restante = orcamento.limiteMensal
            .subtract(totalGasto);

        BigDecimal percentual = totalGasto
            .multiply(BigDecimal.valueOf(100))
            .divide(
                orcamento.limiteMensal,
                2,
                RoundingMode.HALF_UP
            );

        String situacao;

        if (percentual.compareTo(
                BigDecimal.valueOf(100)) > 0) {

            situacao = "ULTRAPASSADO";

        } else if (percentual.compareTo(
                BigDecimal.valueOf(80)) >= 0) {

            situacao = "ATENCAO";

        } else {

            situacao = "NORMAL";
        }

        return new SituacaoOrcamentoDTO(
            orcamento.id,
            orcamento.categoriaId,
            orcamento.limiteMensal,
            totalGasto,
            restante,
            percentual,
            situacao
        );
    }
}