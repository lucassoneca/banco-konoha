package br.com.lucasbezerra.bancokonoha.exception;

/** O pedido foi entendido, mas quebra uma regra do sistema. Vira resposta 422. */
public class RegraDeNegocioException extends RuntimeException {
    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
