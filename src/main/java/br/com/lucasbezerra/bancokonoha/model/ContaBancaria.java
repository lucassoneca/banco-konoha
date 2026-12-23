package br.com.lucasbezerra.bancokonoha.model;

import br.com.lucasbezerra.bancokonoha.exception.RegraDeNegocioException;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Regras comuns a todas as contas. Cada tipo só informa o que tem de diferente:
 * o imposto do depósito e o limite além do saldo.
 */
@Entity
@Table(name = "contas")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE) // todos os tipos na mesma tabela
@DiscriminatorColumn(name = "tipo")
@Getter
@NoArgsConstructor
public abstract class ContaBancaria implements Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Sem setter: o saldo só muda por depositar e sacar
    private BigDecimal saldo = BigDecimal.ZERO;

    // muitas contas para um cliente
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    protected ContaBancaria(Cliente cliente) {
        this.cliente = cliente;
    }

    public abstract TipoConta getTipo();

    /** Quanto a conta pode ficar negativa. */
    public abstract BigDecimal getLimite();

    @Override
    public BigDecimal consultarSaldo() {
        return saldo;
    }

    @Override
    public void depositar(BigDecimal valor) {
        validar(valor);
        saldo = saldo.add(valor).subtract(calcularImposto(valor));
    }

    @Override
    public void sacar(BigDecimal valor) {
        validar(valor);
        if (saldo.add(getLimite()).compareTo(valor) < 0) {
            throw new RegraDeNegocioException("Saldo insuficiente para esta operação.");
        }
        saldo = saldo.subtract(valor);
    }

    private void validar(BigDecimal valor) {
        if (valor == null || valor.signum() <= 0) {
            throw new RegraDeNegocioException("O valor precisa ser maior que zero.");
        }
    }
}
