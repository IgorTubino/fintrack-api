package br.edu.fintrack.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(
    name = "orcamentos",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"usuario_id", "categoria_id"}
    )
)
public class Orcamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "categoria_id", nullable = false)
    public Long categoriaId;

    @Column(nullable = false, precision = 15, scale = 2)
    public BigDecimal limiteMensal;

    @Column(name = "usuario_id", nullable = false)
    public String usuarioId;
}