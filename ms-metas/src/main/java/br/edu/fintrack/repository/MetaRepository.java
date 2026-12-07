package br.edu.fintrack.repository;

import br.edu.fintrack.entity.Meta;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class MetaRepository
        implements PanacheRepository<Meta> {

    public List<Meta> buscarPorUsuario(String usuarioId) {
        return list("usuarioId", usuarioId);
    }
}