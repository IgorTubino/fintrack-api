package br.edu.fintrack.client;

import br.edu.fintrack.dto.CategoriaDTO;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import org.jboss.logging.Logger;

import java.math.BigDecimal;
import java.util.List;

import org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders;

@Path("/api")
@RegisterRestClient(configKey = "transacoes-api")
@RegisterClientHeaders
@Produces(MediaType.APPLICATION_JSON)
public interface TransacoesClient {

    @GET
    @Path("/categorias")
    @Timeout(2000)
    @CircuitBreaker(
        requestVolumeThreshold = 4,
        failureRatio = 0.5,
        delay = 5000
    )
    @Fallback(fallbackMethod = "categoriasFallback")
    List<CategoriaDTO> listarCategorias();

    @GET
    @Path("/transacoes/categoria/{id}/total")
    @Timeout(2000)
    @CircuitBreaker(
        requestVolumeThreshold = 4,
        failureRatio = 0.5,
        delay = 5000
    )
    @Fallback(fallbackMethod = "totalFallback")
    BigDecimal totalPorCategoria(
        @PathParam("id") Long id
    );

    default List<CategoriaDTO> categoriasFallback() {

        Logger.getLogger(TransacoesClient.class)
            .warn("Servico de categorias indisponivel");

        throw new ServiceUnavailableException(
            "Servico de transacoes temporariamente indisponivel"
        );
    }

    default BigDecimal totalFallback(Long id) {

        Logger.getLogger(TransacoesClient.class)
            .warnf(
                "Nao foi possivel consultar gastos da categoria %d",
                id
            );

        throw new ServiceUnavailableException(
            "Nao foi possivel consultar o total de gastos"
        );
    }
}