package code.leofaria.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import code.leofaria.shared.valueobject.Dinheiro;

public record SimulacaoEmprestimoRequest(

        @NotNull(message = "ID do produto é obrigatório") @Positive(message = "ID do produto deve ser positivo") Long idProduto,

        @NotNull(message = "Valor solicitado é obrigatório") @Positive(message = "Valor solicitado deve ser positivo") Double valorSolicitado,

        @NotNull(message = "Prazo em meses é obrigatório") @Positive(message = "Prazo deve ser positivo") Integer prazoMeses

) {
    @JsonIgnore
    public Dinheiro getValorSolicitadoComoDinheiro() {
        return Dinheiro.de(this.valorSolicitado);
    }
}