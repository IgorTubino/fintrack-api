package br.edu.fintrack.service;

import br.edu.fintrack.dto.CategoriaDTO;
import br.edu.fintrack.entity.Categoria;
import br.edu.fintrack.repository.CategoriaRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class CategoriaService {

    @Inject
    CategoriaRepository repository;

    @Transactional
    public Categoria cadastrar(
            CategoriaDTO dto, String usuarioId) {

        Categoria categoria = new Categoria();

        categoria.nome = dto.nome();
        categoria.tipo = dto.tipo();
        categoria.usuarioId = usuarioId;

        repository.persist(categoria);

        return categoria;
    }

    public List<Categoria> listar(String usuarioId) {
        return repository.buscarPorUsuario(usuarioId);
    }
}