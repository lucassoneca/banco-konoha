package br.com.lucasbezerra.bancokonoha.dto;

import java.time.Instant;

/** Formato único de todos os erros da API. */
public record ErroResponse(int status, String mensagem, String caminho, Instant momento) {
}
