package code.leofaria.shared.exception;

import code.leofaria.exception.ProdutoNaoEncontradoException;
import code.leofaria.exception.ValidacaoException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.stream.Collectors;

/**
 * Manipulador global de exceções para respostas padronizadas.
 */
@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception exception) {

        if (exception instanceof ValidacaoException validacaoEx) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("VALIDACAO_ERROR", validacaoEx.getMessage()))
                    .build();
        }

        if (exception instanceof ProdutoNaoEncontradoException produtoEx) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse("PRODUTO_NAO_ENCONTRADO", produtoEx.getMessage()))
                    .build();
        }

        if (exception instanceof ConstraintViolationException constraintEx) {
            String mensagem = constraintEx.getConstraintViolations()
                    .stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining(", "));

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("CONSTRAINT_VIOLATION", mensagem))
                    .build();
        }

        if (exception instanceof IllegalArgumentException illegalArgEx) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("ARGUMENTO_INVALIDO", illegalArgEx.getMessage()))
                    .build();
        }

        // Para outras exceções, deixa o framework lidar naturalmente
        // Isso permite que códigos como 415, 404, etc. funcionem corretamente
        return null;
    }
}