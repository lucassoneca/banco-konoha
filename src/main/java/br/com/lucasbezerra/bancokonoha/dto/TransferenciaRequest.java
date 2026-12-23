package br.com.lucasbezerra.bancokonoha.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferenciaRequest(
        @NotNull(message = "Informe a conta de destino") Long destinoId,

        @NotNull(message = "Informe o valor")
        @DecimalMin(value = "0.01", message = "O valor mínimo é R$ 0,01")
        @DecimalMax(value = "100000", message = "O valor máximo por operação é R$ 100.000,00")
        @Digits(integer = 6, fraction = 2, message = "Use no máximo duas casas decimais")
        BigDecimal valor
) {
}
