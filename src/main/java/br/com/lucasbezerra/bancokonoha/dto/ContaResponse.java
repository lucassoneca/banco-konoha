package br.com.lucasbezerra.bancokonoha.dto;

import br.com.lucasbezerra.bancokonoha.model.ContaBancaria;
import br.com.lucasbezerra.bancokonoha.model.TipoConta;

import java.math.BigDecimal;

public record ContaResponse(Long id, TipoConta tipo, Long clienteId, String titular,
                            BigDecimal saldo, BigDecimal limite) {

    public ContaResponse(ContaBancaria conta) {
        this(conta.getId(), conta.getTipo(), conta.getCliente().getId(), conta.getCliente().getNome(),
                conta.consultarSaldo(), conta.getLimite());
    }
}
