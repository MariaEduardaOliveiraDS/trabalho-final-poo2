package Shoppe.exception;

/**
 * Excecao lancada quando uma busca por ID (CPF, codigo ou ID do pedido)
 * nao encontra nenhum registro cadastrado.
 */
public class EntidadeNaoEncontradaException extends Exception {
    public EntidadeNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}