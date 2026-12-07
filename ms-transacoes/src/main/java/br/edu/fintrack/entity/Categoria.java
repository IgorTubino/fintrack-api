package br.edu.fintrack.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 100)
    public String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public TipoTransacao tipo;

    @Column(nullable = false)
    public String usuarioId;
}