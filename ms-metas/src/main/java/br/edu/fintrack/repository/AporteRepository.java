package br.edu.fintrack.repository;

import br.edu.fintrack.entity.Aporte;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class AporteRepository
        implements PanacheRepository<Aporte> {

    public List<Aporte> buscarPorMeta(Long metaId) {
        return list(
            "meta.id = ?1 order by dataHora desc",
            metaId
        );
    }
}