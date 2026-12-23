package br.com.lucasbezerra.bancokonoha.dto;

import br.com.lucasbezerra.bancokonoha.model.TipoConta;
import jakarta.validation.constraints.NotNull;

public record ContaRequest(
        @NotNull(message = "Escolha o cliente") Long clienteId,
        @NotNull(message = "Escolha o tipo da conta") TipoConta tipo
) {
}
