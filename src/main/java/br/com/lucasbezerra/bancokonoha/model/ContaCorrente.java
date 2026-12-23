package br.com.lucasbezerra.bancokonoha.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Não paga imposto no depósito e pode ficar negativa até o limite. */
@Entity
@DiscriminatorValue("CORRENTE")
@NoArgsConstructor
public class ContaCorrente extends ContaBancaria {

    private static final BigDecimal LIMITE = new BigDecimal("500.00");

    public ContaCorrente(Cliente cliente) {
        super(cliente);
    }

    @Override
    public TipoConta getTipo() {
        return TipoConta.CORRENTE;
    }

    @Override
    public BigDecimal getLimite() {
        return LIMITE;
    }

    @Override
    public BigDecimal calcularImposto(BigDecimal valor) {
        return BigDecimal.ZERO;
    }
}
