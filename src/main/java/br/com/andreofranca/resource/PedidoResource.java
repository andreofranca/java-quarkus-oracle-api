package br.com.andreofranca.resource;

import br.com.andreofranca.dto.PedidoDTO;
import br.com.andreofranca.service.PedidoService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Resource = porta de entrada HTTP.
 * Responsabilidade: formato, status code e nada de regra de negócio.
 */
@Path("/pedidos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PedidoResource {

    @Inject
    PedidoService service;

    @GET
    @Path("/{id}")
    public PedidoDTO buscar(@PathParam("id") Long id) {
        return service.buscar(id);
    }

    @POST
    public Response criar(PedidoDTO dto) {
        PedidoDTO criado = service.criar(dto);
        return Response.status(Response.Status.CREATED).entity(criado).build();
    }

    @POST
    @Path("/{id}/baixar")
    public PedidoDTO baixar(@PathParam("id") Long id) {
        return service.baixar(id);
    }
}
