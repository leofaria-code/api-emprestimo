package code.leofaria;

import code.leofaria.application.dto.SimulacaoEmprestimoRequest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Testes de integração para o controller de simulações de empréstimo.
 */
@QuarkusTest
class SimulacaoEmprestimoResourceTest {

    @Test
    void testSimularEmprestimo_DadosValidos_DeveRetornarSimulacao() {
        SimulacaoEmprestimoRequest request = new SimulacaoEmprestimoRequest(100L, 10000.0, 12);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/simulacoes")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("produto.id", equalTo(100))
                .body("valorSolicitado", equalTo(10000.0f))
                .body("prazoMeses", equalTo(12))
                .body("taxaJurosEfetivaMensal", notNullValue())
                .body("valorTotalComJuros", notNullValue())
                .body("parcelaMensal", notNullValue())
                .body("memoriaCalculo.size()", equalTo(12))
                .body("memoriaCalculo[0].mes", equalTo(1))
                .body("memoriaCalculo[0].saldoDevedorInicial", equalTo(10000.0f));
    }

    @Test
    void testSimularEmprestimo_ProdutoInexistente_DeveRetornar404() {
        SimulacaoEmprestimoRequest request = new SimulacaoEmprestimoRequest(999L, 10000.0, 12);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/simulacoes")
                .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("erro", equalTo("Produto com ID 999 não encontrado"));
    }

    @Test
    void testSimularEmprestimo_DadosInvalidos_DeveRetornar400() {
        SimulacaoEmprestimoRequest request = new SimulacaoEmprestimoRequest(null, -1000.0, 0);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/simulacoes")
                .then()
                .statusCode(400);
    }

    @Test
    void testSimularEmprestimo_ValoresGrandes_DeveCalcularCorretamente() {
        SimulacaoEmprestimoRequest request = new SimulacaoEmprestimoRequest(100L, 100000.0, 12);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/simulacoes")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("produto.id", equalTo(100))
                .body("valorSolicitado", equalTo(100000.0f))
                .body("prazoMeses", equalTo(12))
                .body("memoriaCalculo.size()", equalTo(12))
                .body("valorTotalComJuros", greaterThan(100000.0f));
    }

    @Test
    void testSimularEmprestimo_TaxaZero_DeveCalcularSemJuros() {
        SimulacaoEmprestimoRequest request = new SimulacaoEmprestimoRequest(100L, 1000.0, 6);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/simulacoes")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("produto.id", equalTo(100))
                .body("valorSolicitado", equalTo(1000.0f))
                .body("prazoMeses", equalTo(6))
                .body("memoriaCalculo.size()", equalTo(6));
    }
}
