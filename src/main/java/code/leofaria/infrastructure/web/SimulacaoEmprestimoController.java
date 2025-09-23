package code.leofaria.infrastructure.web;

import code.leofaria.application.dto.SimulacaoEmprestimoRequest;
import code.leofaria.application.dto.SimulacaoEmprestimoResponse;
import code.leofaria.application.usecase.SimularEmprestimoUseCase;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Controlador REST para simulações de empréstimo.
 * Camada de infraestrutura que expõe os use cases da aplicação.
 */
@Path("/api/simulacoes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SimulacaoEmprestimoController {

    private static final Logger logger = LoggerFactory.getLogger(SimulacaoEmprestimoController.class);

    @Inject
    SimularEmprestimoUseCase simularEmprestimoUseCase;

    /**
     * Endpoint para calcular simulação de empréstimo
     */
    @POST
    public Response simular(@Valid SimulacaoEmprestimoRequest request) {
        logger.info("Recebida solicitação de simulação para produto: {}", request.idProduto());

        try {
            SimulacaoEmprestimoResponse response = simularEmprestimoUseCase.executar(request);

            logger.info("Simulação realizada com sucesso para produto: {}", request.idProduto());
            return Response.ok(response).build();

        } catch (Exception e) {
            logger.error("Erro ao processar simulação: {}", e.getMessage(), e);
            throw e; // Re-throw para que o GlobalExceptionHandler trate
        }
    }
}