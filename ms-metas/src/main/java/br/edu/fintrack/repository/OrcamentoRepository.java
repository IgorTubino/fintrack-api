package br.edu.fintrack.repository;

import br.edu.fintrack.entity.Orcamento;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class OrcamentoRepository
        implements PanacheRepository<Orcamento> {

    public List<Orcamento> buscarPorUsuario(
            String usuarioId) {

        return list("usuarioId", usuarioId);
    }

    public Orcamento buscarPorCategoria(
            String usuarioId, Long categoriaId) {

        return find(
            "usuarioId = ?1 and categoriaId = ?2",
            usuarioId, categoriaId
        ).firstResult();
    }
}