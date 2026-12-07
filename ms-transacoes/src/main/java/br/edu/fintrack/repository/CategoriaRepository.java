package br.edu.fintrack.repository;

import br.edu.fintrack.entity.Categoria;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class CategoriaRepository
        implements PanacheRepository<Categoria> {

    public List<Categoria> buscarPorUsuario(String usuarioId) {
        return list("usuarioId", usuarioId);
    }
}