package code.leofaria.exception;

/**
 * Exceção lançada quando há erro de validação nos dados de entrada.
 */
public class ValidacaoException extends RuntimeException {

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
