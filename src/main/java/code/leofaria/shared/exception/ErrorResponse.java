package code.leofaria.shared.exception;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

/**
 * DTO para respostas de erro padronizadas.
 */
public record ErrorResponse(
        String codigo,
        @JsonProperty("erro") String mensagem,
        LocalDateTime timestamp,
        String path) {

    /**
     * Construtor simplificado
     */
    public ErrorResponse(String codigo, String mensagem) {
        this(codigo, mensagem, LocalDateTime.now(), null);
    }

    /**
     * Construtor com path
     */
    public ErrorResponse(String codigo, String mensagem, String path) {
        this(codigo, mensagem, LocalDateTime.now(), path);
    }
}