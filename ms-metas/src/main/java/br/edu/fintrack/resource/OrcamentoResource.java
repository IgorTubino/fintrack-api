package br.edu.fintrack.resource;

import br.edu.fintrack.dto.OrcamentoDTO;
import br.edu.fintrack.dto.SituacaoOrcamentoDTO;
import br.edu.fintrack.entity.Orcamento;
import br.edu.fintrack.service.OrcamentoService;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

import jakarta.annotation.security.RolesAllowed;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/orcamentos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("usuario")
public class OrcamentoResource {

    @Inject
    OrcamentoService service;

    @Inject
    JsonWebToken jwt;

    @POST
    public Response cadastrar(
            @NotNull @Valid OrcamentoDTO dto) {

        Orcamento orcamento = service.cadastrar(
            dto, jwt.getSubject()
        );

        return Response.status(Response.Status.CREATED)
                .entity(orcamento)
                .build();
    }

    @GET
    public List<Orcamento> listar() {
        return service.listar(jwt.getSubject());
    }

    @GET
    @Path("/{id}/situacao")
    public SituacaoOrcamentoDTO consultarSituacao(
            @PathParam("id") Long id) {

        return service.consultarSituacao(
            id, jwt.getSubject()
        );
    }
}