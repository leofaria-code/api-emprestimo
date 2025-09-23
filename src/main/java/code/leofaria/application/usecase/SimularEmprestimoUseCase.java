package code.leofaria.application.usecase;

import code.leofaria.application.dto.SimulacaoEmprestimoRequest;
import code.leofaria.application.dto.SimulacaoEmprestimoResponse;
import code.leofaria.domain.entity.ProdutoEmprestimo;
import code.leofaria.domain.service.ICalculadoraFinanceira;
import code.leofaria.exception.ProdutoNaoEncontradoException;
import code.leofaria.exception.ValidacaoException;
import code.leofaria.shared.valueobject.Dinheiro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Use Case para simulação de empréstimo.
 * Orquestra a lógica de negócio para calcular simulações.
 */
@ApplicationScoped
public class SimularEmprestimoUseCase {

    private static final Logger logger = LoggerFactory.getLogger(SimularEmprestimoUseCase.class);

    @Inject
    ICalculadoraFinanceira calculadoraFinanceira;

    /**
     * Executa a simulação de empréstimo
     */
    public SimulacaoEmprestimoResponse executar(SimulacaoEmprestimoRequest request) {
        logger.info("Iniciando simulação - Produto: {}, Valor: {}, Prazo: {}",
                request.idProduto(), request.valorSolicitado(), request.prazoMeses());

        // Busca o produto
        ProdutoEmprestimo produto = buscarProduto(request.idProduto());

        // Valida regras de negócio
        validarRegrasDeNegocio(produto, request);

        // Executa cálculos
        SimulacaoEmprestimoResponse response = calcularSimulacao(produto, request);

        logger.info("Simulação concluída - Parcela: {}, Total: {}",
                response.parcelaMensal(), response.valorTotalComJuros());

        return response;
    }

    private ProdutoEmprestimo buscarProduto(Long idProduto) {
        ProdutoEmprestimo produto = ProdutoEmprestimo.findById(idProduto);
        if (produto == null) {
            throw new ProdutoNaoEncontradoException(idProduto);
        }
        return produto;
    }

    private void validarRegrasDeNegocio(ProdutoEmprestimo produto, SimulacaoEmprestimoRequest request) {
        // Usa método de domínio da entidade
        if (!produto.isPrazoValido(request.prazoMeses())) {
            throw new ValidacaoException(
                    String.format("Prazo solicitado (%d meses) excede o prazo máximo do produto (%d meses)",
                            request.prazoMeses(), produto.prazoMaximoMeses));
        }
    }

    private SimulacaoEmprestimoResponse calcularSimulacao(ProdutoEmprestimo produto,
            SimulacaoEmprestimoRequest request) {
        // Converte para Value Object
        Dinheiro valorSolicitado = request.getValorSolicitadoComoDinheiro();

        // Usa método de domínio da entidade
        double taxaMensal = produto.calcularTaxaMensal();

        // Calcula parcela usando calculadora financeira
        Dinheiro parcelaMensal = calculadoraFinanceira.calcularParcelaPeloSistemaPrice(
                valorSolicitado, taxaMensal, request.prazoMeses());

        // Calcula valor total
        Dinheiro valorTotal = parcelaMensal.multiplicar(request.prazoMeses());

        // Gera memória de cálculo
        List<SimulacaoEmprestimoResponse.MemoriaCalculo> memoria = gerarMemoriaCalculo(valorSolicitado, taxaMensal,
                parcelaMensal, request.prazoMeses());

        return new SimulacaoEmprestimoResponse(
                produto,
                valorSolicitado,
                request.prazoMeses(),
                taxaMensal,
                valorTotal,
                parcelaMensal,
                memoria,
                LocalDateTime.now(),
                gerarResumo(valorSolicitado, valorTotal, parcelaMensal));
    }

    private List<SimulacaoEmprestimoResponse.MemoriaCalculo> gerarMemoriaCalculo(
            Dinheiro valorSolicitado, double taxaMensal, Dinheiro parcelaMensal, int prazoMeses) {

        List<SimulacaoEmprestimoResponse.MemoriaCalculo> memoria = new ArrayList<>();
        Dinheiro saldoDevedor = valorSolicitado;

        for (int mes = 1; mes <= prazoMeses; mes++) {
            Dinheiro saldoInicial = saldoDevedor;
            Dinheiro juros = saldoDevedor.multiplicar(taxaMensal);
            Dinheiro amortizacao = parcelaMensal.subtrair(juros);
            Dinheiro saldoFinal = saldoDevedor.subtrair(amortizacao);

            memoria.add(new SimulacaoEmprestimoResponse.MemoriaCalculo(
                    mes, saldoInicial, juros, amortizacao, saldoFinal));

            saldoDevedor = saldoFinal;
        }

        return memoria;
    }

    private String gerarResumo(Dinheiro valorSolicitado, Dinheiro valorTotal, Dinheiro parcela) {
        Dinheiro totalJuros = valorTotal.subtrair(valorSolicitado);
        return String.format("Empréstimo: %s | Parcela: %s | Total Juros: %s",
                valorSolicitado, parcela, totalJuros);
    }
}