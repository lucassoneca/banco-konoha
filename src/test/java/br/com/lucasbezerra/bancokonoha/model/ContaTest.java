package br.com.lucasbezerra.bancokonoha.model;

import br.com.lucasbezerra.bancokonoha.exception.RegraDeNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Regras das contas, sem Spring e sem banco de dados. */
class ContaTest {

    private final Cliente cliente = new Cliente("Teste");
    private final Conta corrente = new ContaCorrente(cliente);
    private final Conta poupanca = new ContaPoupanca(cliente);

    @Test
    void depositosSeSomamNaContaCorrente() {
        corrente.depositar(valor("100"));
        corrente.depositar(valor("50.25"));
        assertThat(corrente.consultarSaldo()).isEqualByComparingTo("150.25");
    }

    @Test
    void poupancaDescontaUmPorCentoSemPerderOSaldoAnterior() {
        poupanca.depositar(valor("100"));
        poupanca.depositar(valor("50"));
        assertThat(poupanca.consultarSaldo()).isEqualByComparingTo("148.50");
    }

    @Test
    void contaCorrenteUsaOLimiteMasNaoPassaDele() {
        corrente.sacar(valor("500"));
        assertThat(corrente.consultarSaldo()).isEqualByComparingTo("-500");
        assertThatThrownBy(() -> corrente.sacar(valor("0.01"))).isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void poupancaNaoFicaNegativa() {
        poupanca.depositar(valor("100"));
        assertThatThrownBy(() -> poupanca.sacar(valor("99.01"))).isInstanceOf(RegraDeNegocioException.class);
        poupanca.sacar(valor("99"));
        assertThat(poupanca.consultarSaldo()).isEqualByComparingTo("0");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-10"})
    void valorPrecisaSerPositivo(String invalido) {
        assertThatThrownBy(() -> corrente.depositar(valor(invalido))).isInstanceOf(RegraDeNegocioException.class);
        assertThatThrownBy(() -> corrente.sacar(valor(invalido))).isInstanceOf(RegraDeNegocioException.class);
    }

    private BigDecimal valor(String texto) {
        return new BigDecimal(texto);
    }
}
