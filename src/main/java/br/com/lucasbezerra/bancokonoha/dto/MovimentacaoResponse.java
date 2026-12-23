package br.com.lucasbezerra.bancokonoha.dto;

import br.com.lucasbezerra.bancokonoha.model.Movimentacao;
import br.com.lucasbezerra.bancokonoha.model.TipoMovimentacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimentacaoResponse(Long id, TipoMovimentacao tipo, String descricao, BigDecimal valor,
                                   BigDecimal saldoDepois, LocalDateTime dataHora) {

    public MovimentacaoResponse(Movimentacao m) {
        this(m.getId(), m.getTipo(), m.getDescricao(), m.getValor(), m.getSaldoDepois(), m.getDataHora());
    }
}
