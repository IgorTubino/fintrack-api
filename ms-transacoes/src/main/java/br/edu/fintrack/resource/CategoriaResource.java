package br.edu.fintrack.resource;

import br.edu.fintrack.dto.CategoriaDTO;
import br.edu.fintrack.entity.Categoria;
import br.edu.fintrack.service.CategoriaService;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

import jakarta.annotation.security.RolesAllowed;

import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/categorias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("usuario")
public class CategoriaResource {

    @Inject
    CategoriaService service;

    @Inject
    JsonWebToken jwt;

    @POST
    public Response cadastrar(@NotNull @Valid CategoriaDTO dto) {

        Categoria categoria =
                service.cadastrar(dto, jwt.getSubject());

        return Response.status(Response.Status.CREATED)
                .entity(categoria)
                .build();
    }

    @GET
    public List<Categoria> listar() {
        return service.listar(jwt.getSubject());
    }
}