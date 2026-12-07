package br.edu.fintrack.resource;

import br.edu.fintrack.dto.MetaDTO;
import br.edu.fintrack.dto.AporteDTO;
import br.edu.fintrack.dto.ProgressoDTO;

import br.edu.fintrack.entity.Meta;
import br.edu.fintrack.entity.Aporte;
import br.edu.fintrack.service.MetaService;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

import jakarta.annotation.security.RolesAllowed;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/metas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("usuario")
public class MetaResource {

    @Inject
    MetaService service;

    @Inject
    JsonWebToken jwt;

    @POST
    public Response cadastrar(
            @NotNull @Valid MetaDTO dto) {

        Meta meta = service.cadastrar(
            dto, jwt.getSubject()
        );

        return Response.status(Response.Status.CREATED)
                .entity(meta)
                .build();
    }

    @GET
    public List<Meta> listar() {
        return service.listar(jwt.getSubject());
    }

    @GET
    @Path("/{id}")
    public Meta buscar(@PathParam("id") Long id) {
        return service.buscar(id, jwt.getSubject());
    }

    @POST
    @Path("/{id}/aportes")
    public Response realizarAporte(
            @PathParam("id") Long id,
            @NotNull @Valid AporteDTO dto) {

        Aporte aporte = service.realizarAporte(
            id, dto, jwt.getSubject()
        );

        return Response.status(Response.Status.CREATED)
                .entity(aporte)
                .build();
    }

    @GET
    @Path("/{id}/aportes")
    public List<Aporte> listarAportes(
            @PathParam("id") Long id) {

        return service.listarAportes(
            id, jwt.getSubject()
        );
    }

    @GET
    @Path("/{id}/progresso")
    public ProgressoDTO progresso(
            @PathParam("id") Long id) {

        return service.progresso(
            id, jwt.getSubject()
        );
    }
}