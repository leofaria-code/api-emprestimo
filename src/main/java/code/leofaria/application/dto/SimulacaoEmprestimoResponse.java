package code.leofaria.application.dto;

import code.leofaria.domain.entity.ProdutoEmprestimo;
import code.leofaria.shared.valueobject.Dinheiro;
import java.time.LocalDateTime;
import java.util.List;

public record SimulacaoEmprestimoResponse(
        ProdutoEmprestimo produto,
        Dinheiro valorSolicitado,
        Integer prazoMeses,
        Double taxaJurosEfetivaMensal,
        Dinheiro valorTotalComJuros,
        Dinheiro parcelaMensal,
        List<MemoriaCalculo> memoriaCalculo,
        LocalDateTime dataSimulacao,
        String resumoFinanceiro) {
    public SimulacaoEmprestimoResponse(ProdutoEmprestimo produto, Double valorSolicitado,
            Integer prazoMeses, Double taxaJurosEfetivaMensal,
            Double valorTotalComJuros, Double parcelaMensal,
            List<MemoriaCalculo> memoriaCalculo) {
        this(
                produto,
                Dinheiro.de(valorSolicitado),
                prazoMeses,
                taxaJurosEfetivaMensal,
                Dinheiro.de(valorTotalComJuros),
                Dinheiro.de(parcelaMensal),
                memoriaCalculo,
                LocalDateTime.now(),
                gerarResumoFinanceiro(valorSolicitado, valorTotalComJuros, parcelaMensal));
    }

    private static String gerarResumoFinanceiro(Double valorSolicitado, Double valorTotal, Double parcela) {
        Double totalJuros = valorTotal - valorSolicitado;
        Double percentualJuros = (totalJuros / valorSolicitado) * 100;

        return String.format(
                "Empréstimo: R$ %.2f | Parcela: R$ %.2f | Total Juros: R$ %.2f (%.1f%%)",
                valorSolicitado, parcela, totalJuros, percentualJuros);
    }

    public Double calcularCETAproximado() {
        if (valorSolicitado.valor().doubleValue() == 0)
            return 0.0;

        Double totalJuros = valorTotalComJuros.valor().doubleValue() - valorSolicitado.valor().doubleValue();
        return (totalJuros / valorSolicitado.valor().doubleValue()) * 100;
    }

    // Métodos de compatibilidade para facilitar migração de testes
    public Double getValorSolicitadoAsDouble() {
        return valorSolicitado.valor().doubleValue();
    }

    public Double getValorTotalComJurosAsDouble() {
        return valorTotalComJuros.valor().doubleValue();
    }

    public Double getParcelaMensalAsDouble() {
        return parcelaMensal.valor().doubleValue();
    }

    public static record MemoriaCalculo(
            Integer mes,
            Dinheiro saldoDevedorInicial,
            Dinheiro juros,
            Dinheiro amortizacao,
            Dinheiro saldoDevedorFinal) {

        public MemoriaCalculo(Integer mes, Double saldoDevedorInicial, Double juros,
                Double amortizacao, Double saldoDevedorFinal) {
            this(
                    mes,
                    Dinheiro.de(saldoDevedorInicial),
                    Dinheiro.de(juros),
                    Dinheiro.de(amortizacao),
                    Dinheiro.de(saldoDevedorFinal));
        }

        // Métodos de compatibilidade para facilitar migração de testes
        public Double getSaldoDevedorInicialAsDouble() {
            return saldoDevedorInicial.valor().doubleValue();
        }

        public Double getJurosAsDouble() {
            return juros.valor().doubleValue();
        }

        public Double getAmortizacaoAsDouble() {
            return amortizacao.valor().doubleValue();
        }

        public Double getSaldoDevedorFinalAsDouble() {
            return saldoDevedorFinal.valor().doubleValue();
        }
    }
}