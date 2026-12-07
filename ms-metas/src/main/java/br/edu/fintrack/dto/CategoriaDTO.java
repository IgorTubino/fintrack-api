package br.edu.fintrack.dto;

public record CategoriaDTO(
    Long id,
    String nome,
    String tipo,
    String usuarioId
) {}