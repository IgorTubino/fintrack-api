package br.edu.fintrack.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "aportes")
public class Aporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, precision = 15, scale = 2)
    public BigDecimal valor;

    @Column(nullable = false)
    public LocalDateTime dataHora;

    @ManyToOne(optional = false)
    @JoinColumn(name = "meta_id", nullable = false)
    public Meta meta;
}