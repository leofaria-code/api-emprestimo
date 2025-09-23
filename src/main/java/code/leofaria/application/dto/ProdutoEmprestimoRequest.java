package code.leofaria.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO para criação e atualização de produtos de empréstimo.
 * Usando Record para garantir imutabilidade e reduzir boilerplate.
 */
public record ProdutoEmprestimoRequest(

        @NotBlank(message = "Nome do produto é obrigatório") String nome,

        @NotNull(message = "Taxa de juros anual é obrigatória") @Positive(message = "Taxa de juros deve ser positiva") Double taxaJurosAnual,

        @NotNull(message = "Prazo máximo em meses é obrigatório") @Positive(message = "Prazo máximo deve ser positivo") Integer prazoMaximoMeses

) {
}