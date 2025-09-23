package code.leofaria.infrastructure.web;

import code.leofaria.application.dto.ProdutoEmprestimoRequest;
import code.leofaria.domain.entity.ProdutoEmprestimo;
import code.leofaria.exception.ProdutoNaoEncontradoException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/api/produtos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProdutoEmprestimoController {

    @GET
    public Response listarTodos() {
        List<ProdutoEmprestimo> produtos = ProdutoEmprestimo.listAll();
        return Response.ok(produtos).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        ProdutoEmprestimo produto = ProdutoEmprestimo.findById(id);
        if (produto == null) {
            throw new ProdutoNaoEncontradoException("Produto com ID " + id + " não encontrado");
        }
        return Response.ok(produto).build();
    }

    @POST
    @Transactional
    public Response criar(@Valid ProdutoEmprestimoRequest request) {
        ProdutoEmprestimo produto = new ProdutoEmprestimo();
        produto.nome = request.nome();
        produto.taxaJurosAnual = request.taxaJurosAnual();
        produto.prazoMaximoMeses = request.prazoMaximoMeses();

        produto.persist();
        return Response.status(Response.Status.CREATED).entity(produto).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response atualizar(@PathParam("id") Long id, @Valid ProdutoEmprestimoRequest request) {
        ProdutoEmprestimo produto = ProdutoEmprestimo.findById(id);
        if (produto == null) {
            throw new ProdutoNaoEncontradoException("Produto com ID " + id + " não encontrado");
        }

        produto.nome = request.nome();
        produto.taxaJurosAnual = request.taxaJurosAnual();
        produto.prazoMaximoMeses = request.prazoMaximoMeses();

        return Response.ok(produto).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response excluir(@PathParam("id") Long id) {
        ProdutoEmprestimo produto = ProdutoEmprestimo.findById(id);
        if (produto == null) {
            throw new ProdutoNaoEncontradoException("Produto com ID " + id + " não encontrado");
        }

        produto.delete();
        return Response.status(Response.Status.NO_CONTENT).build();
    }
}