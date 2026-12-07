package br.edu.fintrack.resource;

import br.edu.fintrack.dto.TransacaoDTO;
import br.edu.fintrack.dto.ResumoDTO;
import br.edu.fintrack.entity.Transacao;
import br.edu.fintrack.service.TransacaoService;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;
import java.util.List;

import jakarta.annotation.security.RolesAllowed;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/transacoes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("usuario")
public class TransacaoResource {

    @Inject
    TransacaoService service;

    @Inject
    JsonWebToken jwt;

    @POST
    public Response cadastrar(
            @NotNull @Valid TransacaoDTO dto) {

        Transacao transacao =
            service.cadastrar(dto, jwt.getSubject());

        return Response.status(Response.Status.CREATED)
                .entity(transacao)
                .build();
    }

    @GET
    public List<Transacao> listar() {
        return service.listar(jwt.getSubject());
    }

    @GET
    @Path("/resumo")
    public ResumoDTO resumo() {
        return service.resumo(jwt.getSubject());
    }

    @GET
    @Path("/categoria/{id}/total")
public BigDecimal totalPorCategoria(
    @PathParam("id") Long id
    ) {

        return service.totalPorCategoria(jwt.getSubject(), id);
    }
}