package code.leofaria.domain.service;

import code.leofaria.shared.valueobject.Dinheiro;

/**
 * Interface de domínio para cálculos financeiros.
 * Define operações matemáticas financeiras independentes de infraestrutura.
 */
public interface ICalculadoraFinanceira {

    /**
     * Calcula a parcela mensal usando o sistema Price (SAC Francês)
     * 
     * @param valorPrincipal Valor principal do empréstimo
     * @param taxaMensal     Taxa de juros mensal (decimal)
     * @param numeroParcelas Número de parcelas
     * @return Valor da parcela mensal
     */
    Dinheiro calcularParcelaPeloSistemaPrice(Dinheiro valorPrincipal, double taxaMensal, int numeroParcelas);

    /**
     * Converte taxa anual para mensal usando juros compostos
     * 
     * @param taxaAnual Taxa anual em percentual
     * @return Taxa mensal em decimal
     */
    double converterTaxaAnualParaMensal(double taxaAnual);
}