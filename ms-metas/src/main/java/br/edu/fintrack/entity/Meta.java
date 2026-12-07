package br.edu.fintrack.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "metas")
public class Meta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 100)
    public String nome;

    @Column(nullable = false, precision = 15, scale = 2)
    public BigDecimal valorObjetivo;

    @Column(nullable = false, precision = 15, scale = 2)
    public BigDecimal valorAtual = BigDecimal.ZERO;

    public LocalDate prazo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public StatusMeta status = StatusMeta.EM_ANDAMENTO;

    @Column(nullable = false)
    public String usuarioId;
}