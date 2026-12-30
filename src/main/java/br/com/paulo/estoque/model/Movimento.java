package br.com.paulo.estoque.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.Instant;

/**
 * Histórico de entrada/saída. Só é gravado na mesma transação em que o
 * UPDATE atômico do saldo altera uma linha; saída recusada não grava nada.
 */
@Entity
public class Movimento {

    public enum Tipo { ENTRADA, SAIDA }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Produto produto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tipo tipo;

    @Column(nullable = false)
    private int quantidade;

    @Column(nullable = false)
    private Instant criadoEm;

    protected Movimento() {
    }

    public Movimento(Produto produto, Tipo tipo, int quantidade) {
        this.produto = produto;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.criadoEm = Instant.now();
    }

    public Long getId() { return id; }
    public Produto getProduto() { return produto; }
    public Tipo getTipo() { return tipo; }
    public int getQuantidade() { return quantidade; }
    public Instant getCriadoEm() { return criadoEm; }
}
