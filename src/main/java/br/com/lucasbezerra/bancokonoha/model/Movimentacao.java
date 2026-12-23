package br.com.lucasbezerra.bancokonoha.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Uma linha do extrato. Entradas são positivas e saídas são negativas. */
@Entity
@Table(name = "movimentacoes")
@Getter
@NoArgsConstructor
public class Movimentacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_id")
    private ContaBancaria conta;

    @Enumerated(EnumType.STRING)
    private TipoMovimentacao tipo;

    private String descricao;
    private BigDecimal valor;
    private BigDecimal saldoDepois;
    private LocalDateTime dataHora = LocalDateTime.now();

    public Movimentacao(ContaBancaria conta, TipoMovimentacao tipo, String descricao,
                        BigDecimal valor, BigDecimal saldoDepois) {
        this.conta = conta;
        this.tipo = tipo;
        this.descricao = descricao;
        this.valor = valor;
        this.saldoDepois = saldoDepois;
    }
}
