package code.leofaria.config;

import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.info.Contact;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.info.License;
import org.eclipse.microprofile.openapi.annotations.servers.Server;

import jakarta.ws.rs.core.Application;

/**
 * Configuração da documentação OpenAPI/Swagger.
 */
@OpenAPIDefinition(info = @Info(title = "API de Produtos de Empréstimo", version = "1.0.0", description = "API RESTful para gerenciamento de produtos de empréstimo e simulações com cálculo de juros usando sistema Price", contact = @Contact(name = "CAIXA", email = "contato@caixa.gov.br"), license = @License(name = "MIT License", url = "https://opensource.org/licenses/MIT")), servers = {
        @Server(url = "http://localhost:8080", description = "Servidor de Desenvolvimento")
})
public class OpenAPIConfig extends Application {
}
