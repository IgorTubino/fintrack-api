package br.edu.fintrack.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transacoes")
public class Transacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 255)
    public String descricao;

    @Column(nullable = false, precision = 15, scale = 2)
    public BigDecimal valor;

    @Column(nullable = false)
    public LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public TipoTransacao tipo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    public Categoria categoria;

    @Column(nullable = false)
    public String usuarioId;
}