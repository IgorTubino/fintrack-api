package br.edu.fintrack.service;

import br.edu.fintrack.dto.MetaDTO;
import br.edu.fintrack.dto.AporteDTO;
import br.edu.fintrack.dto.ProgressoDTO;

import br.edu.fintrack.entity.Meta;
import br.edu.fintrack.entity.Aporte;
import br.edu.fintrack.entity.StatusMeta;

import br.edu.fintrack.repository.MetaRepository;
import br.edu.fintrack.repository.AporteRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.BadRequestException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class MetaService {

    @Inject
    MetaRepository metaRepository;

    @Inject
    AporteRepository aporteRepository;

    @Transactional
    public Meta cadastrar(MetaDTO dto, String usuarioId) {

        Meta meta = new Meta();

        meta.nome = dto.nome();
        meta.valorObjetivo = dto.valorObjetivo();
        meta.prazo = dto.prazo();
        meta.usuarioId = usuarioId;
        meta.valorAtual = BigDecimal.ZERO;
        meta.status = StatusMeta.EM_ANDAMENTO;

        metaRepository.persist(meta);

        return meta;
    }

    public List<Meta> listar(String usuarioId) {
        return metaRepository.buscarPorUsuario(usuarioId);
    }

    public Meta buscar(Long id, String usuarioId) {

        Meta meta = metaRepository.find(
            "id = ?1 and usuarioId = ?2",
            id, usuarioId
        ).firstResult();

        if (meta == null) {
            throw new NotFoundException(
                "Meta nao encontrada"
            );
        }

        return meta;
    }

    @Transactional
    public Aporte realizarAporte(
            Long id, AporteDTO dto, String usuarioId) {

        Meta meta = metaRepository.find(
            "id = ?1 and usuarioId = ?2",
            id, usuarioId
        ).withLock(LockModeType.PESSIMISTIC_WRITE)
         .firstResult();

        if (meta == null) {
            throw new NotFoundException(
                "Meta nao encontrada"
            );
        }

        if (meta.status == StatusMeta.CONCLUIDA) {
            throw new BadRequestException(
                "Esta meta ja foi concluida"
            );
        }

        BigDecimal novoValor =
            meta.valorAtual.add(dto.valor());

        if (novoValor.compareTo(meta.valorObjetivo) > 0) {
            throw new BadRequestException(
                "Aporte superior ao valor restante"
            );
        }

        meta.valorAtual = novoValor;

        if (meta.valorAtual.compareTo(
                meta.valorObjetivo) >= 0) {

            meta.status = StatusMeta.CONCLUIDA;
        }

        Aporte aporte = new Aporte();

        aporte.valor = dto.valor();
        aporte.dataHora = LocalDateTime.now();
        aporte.meta = meta;

        aporteRepository.persist(aporte);

        return aporte;
    }

    public ProgressoDTO progresso(
            Long id, String usuarioId) {

        Meta meta = buscar(id, usuarioId);

        BigDecimal percentual = meta.valorAtual
            .multiply(BigDecimal.valueOf(100))
            .divide(
                meta.valorObjetivo,
                2,
                RoundingMode.HALF_UP
            );

        BigDecimal restante = meta.valorObjetivo
            .subtract(meta.valorAtual);

        return new ProgressoDTO(
            meta.id,
            meta.nome,
            meta.valorObjetivo,
            meta.valorAtual,
            restante,
            percentual,
            meta.status
        );
    }

    public List<Aporte> listarAportes(
            Long id, String usuarioId) {

        buscar(id, usuarioId);

        return aporteRepository.buscarPorMeta(id);
    }
}