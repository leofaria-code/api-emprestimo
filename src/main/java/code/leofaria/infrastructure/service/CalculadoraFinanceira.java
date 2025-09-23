package code.leofaria.infrastructure.service;

import code.leofaria.domain.service.ICalculadoraFinanceira;
import code.leofaria.shared.valueobject.Dinheiro;
import code.leofaria.config.EmprestimoConfig;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Implementação da calculadora financeira com configurações externalizadas.
 * Implementa os cálculos do sistema Price com precisão configurável.
 */
@ApplicationScoped
public class CalculadoraFinanceira implements ICalculadoraFinanceira {

    @Inject
    EmprestimoConfig config;

    @Override
    public Dinheiro calcularParcelaPeloSistemaPrice(Dinheiro valorPrincipal, double taxaMensal, int numeroParcelas) {
        if (taxaMensal == 0) {
            // Se taxa for zero, parcela é simplesmente valor dividido pelo prazo
            return valorPrincipal.dividir(numeroParcelas);
        }

        // Fórmula do sistema Price: PMT = PV * [i * (1+i)^n] / [(1+i)^n - 1]
        double fator = Math.pow(1 + taxaMensal, numeroParcelas);
        double valorParcela = valorPrincipal.paraDouble() * (taxaMensal * fator) / (fator - 1);

        // Usa configuração para arredondamento
        RoundingMode roundingMode = RoundingMode.valueOf(config.sistemaPrice().metodoArredondamento());

        BigDecimal parcelaArredondada = BigDecimal.valueOf(valorParcela)
                .setScale(2, roundingMode);

        return Dinheiro.de(parcelaArredondada);
    }

    @Override
    public double converterTaxaAnualParaMensal(double taxaAnual) {
        // Converte percentual para decimal
        double taxaAnualDecimal = taxaAnual / 100.0;

        // Fórmula: (1 + taxaAnual)^(1/12) - 1
        double taxaMensal = Math.pow(1 + taxaAnualDecimal, 1.0 / 12.0) - 1;

        // Usa precisão configurável
        int precisao = config.sistemaPrice().precisaoCalculos();
        return BigDecimal.valueOf(taxaMensal)
                .setScale(precisao, RoundingMode.HALF_UP)
                .doubleValue();
    }
}