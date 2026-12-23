package br.com.lucasbezerra.bancokonoha.model;

import java.math.BigDecimal;

/** O que toda conta do banco sabe fazer. Valores em dinheiro usam BigDecimal, que não perde centavos. */
public interface Conta {

    BigDecimal consultarSaldo();

    void depositar(BigDecimal valor);

    void sacar(BigDecimal valor);

    /** Quanto será descontado de um depósito deste valor. */
    BigDecimal calcularImposto(BigDecimal valor);
}
