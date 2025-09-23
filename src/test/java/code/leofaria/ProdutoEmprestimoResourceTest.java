package code.leofaria;

import code.leofaria.application.dto.ProdutoEmprestimoRequest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Testes de integração para o controller de produtos de empréstimo.
 */
@QuarkusTest
class ProdutoEmprestimoResourceTest {

    @Test
    void testListarProdutos_DeveRetornarListaDeProdutos() {
        given()
                .when()
                .get("/api/produtos")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", greaterThan(0))
                .body("[0].id", notNullValue())
                .body("[0].nome", notNullValue())
                .body("[0].taxaJurosAnual", notNullValue())
                .body("[0].prazoMaximoMeses", notNullValue());
    }

    @Test
    void testBuscarProdutoPorId_ProdutoExistente_DeveRetornarProduto() {
        given()
                .when()
                .get("/api/produtos/100")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(100))
                .body("nome", notNullValue())
                .body("taxaJurosAnual", notNullValue())
                .body("prazoMaximoMeses", notNullValue());
    }

    @Test
    void testBuscarProdutoPorId_ProdutoInexistente_DeveRetornar404() {
        given()
                .when()
                .get("/api/produtos/999")
                .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("erro", equalTo("Produto com ID 999 não encontrado"));
    }

    @Test
    void testCriarProduto_DadosValidos_DeveCriarProduto() {
        ProdutoEmprestimoRequest request = new ProdutoEmprestimoRequest("Empréstimo Teste", 15.0, 12);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/produtos")
                .then()
                .statusCode(201)
                .contentType(ContentType.JSON)
                .body("id", notNullValue())
                .body("nome", equalTo("Empréstimo Teste"))
                .body("taxaJurosAnual", equalTo(15.0f))
                .body("prazoMaximoMeses", equalTo(12));
    }

    @Test
    void testCriarProduto_DadosInvalidos_DeveRetornar400() {
        ProdutoEmprestimoRequest request = new ProdutoEmprestimoRequest("", -5.0, 0);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/produtos")
                .then()
                .statusCode(400);
    }

    @Test
    void testAtualizarProduto_ProdutoExistente_DeveAtualizarProduto() {
        ProdutoEmprestimoRequest request = new ProdutoEmprestimoRequest("Empréstimo Atualizado", 20.0, 18);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/api/produtos/100")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(100))
                .body("nome", equalTo("Empréstimo Atualizado"))
                .body("taxaJurosAnual", equalTo(20.0f))
                .body("prazoMaximoMeses", equalTo(18));
    }

    @Test
    void testAtualizarProduto_ProdutoInexistente_DeveRetornar404() {
        ProdutoEmprestimoRequest request = new ProdutoEmprestimoRequest("Empréstimo Teste", 15.0, 12);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/api/produtos/999")
                .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("erro", equalTo("Produto com ID 999 não encontrado"));
    }

    @Test
    void testExcluirProduto_ProdutoExistente_DeveExcluirProduto() {
        // Primeiro cria um produto para excluir
        ProdutoEmprestimoRequest request = new ProdutoEmprestimoRequest("Empréstimo Para Excluir", 10.0, 6);

        var response = given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/produtos")
                .then()
                .statusCode(201)
                .extract().response();

        Long produtoId = response.jsonPath().getLong("id");

        // Agora exclui o produto
        given()
                .when()
                .delete("/api/produtos/" + produtoId)
                .then()
                .statusCode(204);
    }

    @Test
    void testExcluirProduto_ProdutoInexistente_DeveRetornar404() {
        given()
                .when()
                .delete("/api/produtos/999")
                .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("erro", equalTo("Produto com ID 999 não encontrado"));
    }

}
