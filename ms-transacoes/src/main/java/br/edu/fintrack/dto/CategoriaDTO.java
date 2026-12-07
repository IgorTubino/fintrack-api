package br.edu.fintrack.dto;

import br.edu.fintrack.entity.TipoTransacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoriaDTO(

    @NotBlank
    @Size(max = 100)
    String nome,

    @NotNull
    TipoTransacao tipo

) {}