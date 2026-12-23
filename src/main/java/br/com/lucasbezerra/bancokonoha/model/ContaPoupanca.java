package br.com.lucasbezerra.bancokonoha.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Desconta 1% de imposto de cada depósito e nunca fica negativa. */
@Entity
@DiscriminatorValue("POUPANCA")
@NoArgsConstructor
public class ContaPoupanca extends ContaBancaria {

    private static final BigDecimal IMPOSTO = new BigDecimal("0.01");

    public ContaPoupanca(Cliente cliente) {
        super(cliente);
    }

    @Override
    public TipoConta getTipo() {
        return TipoConta.POUPANCA;
    }

    @Override
    public BigDecimal getLimite() {
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal calcularImposto(BigDecimal valor) {
        return valor.multiply(IMPOSTO).setScale(2, RoundingMode.HALF_EVEN);
    }
}
