package Shoppe.exception;

/**
 * Excecao lancada quando alguma regra de negocio e violada
 * (ex: tentar cadastrar um CPF ou codigo duplicado).
 */
public class RegraNegocioException extends Exception {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}