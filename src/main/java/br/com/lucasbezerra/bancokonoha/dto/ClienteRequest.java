package br.com.lucasbezerra.bancokonoha.dto;

import br.com.lucasbezerra.bancokonoha.model.TipoConta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Todo cliente novo já começa com uma conta. */
public record ClienteRequest(
        @NotBlank(message = "Informe o nome") @Size(max = 80, message = "O nome pode ter até 80 letras") String nome,
        @NotNull(message = "Escolha o tipo da conta") TipoConta tipo
) {
}
