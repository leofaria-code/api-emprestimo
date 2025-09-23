package code.leofaria.domain.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Entidade de domínio que representa um produto de empréstimo.
 * Contém informações sobre o produto como nome, taxa de juros anual e prazo
 * máximo.
 * Esta entidade encapsula as regras de negócio específicas de um produto.
 */
@Entity
public class ProdutoEmprestimo extends PanacheEntity {

    @NotBlank(message = "Nome do produto é obrigatório")
    @Column(nullable = false)
    public String nome;

    @NotNull(message = "Taxa de juros anual é obrigatória")
    @Positive(message = "Taxa de juros deve ser positiva")
    @Column(nullable = false)
    public Double taxaJurosAnual;

    @NotNull(message = "Prazo máximo em meses é obrigatório")
    @Positive(message = "Prazo máximo deve ser positivo")
    @Column(nullable = false)
    public Integer prazoMaximoMeses;

    // Construtor padrão
    public ProdutoEmprestimo() {
    }

    // Construtor com parâmetros
    public ProdutoEmprestimo(String nome, Double taxaJurosAnual, Integer prazoMaximoMeses) {
        this.nome = nome;
        this.taxaJurosAnual = taxaJurosAnual;
        this.prazoMaximoMeses = prazoMaximoMeses;
    }

    /**
     * Método de domínio para validar se um prazo está dentro do limite do produto
     */
    public boolean isPrazoValido(int prazoSolicitado) {
        return prazoSolicitado > 0 && prazoSolicitado <= this.prazoMaximoMeses;
    }

    /**
     * Método de domínio para calcular taxa mensal a partir da taxa anual
     */
    public double calcularTaxaMensal() {
        double taxaAnualDecimal = this.taxaJurosAnual / 100.0;
        return Math.pow(1 + taxaAnualDecimal, 1.0 / 12.0) - 1;
    }
}