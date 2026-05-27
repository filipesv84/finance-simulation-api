package com.simulador.resource;

import com.simulador.domain.Simulacao;
import com.simulador.service.SimulacaoService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/simulacoes") // Define a URL base da API: http://localhost:8080/api/simulacoes
@Produces(MediaType.APPLICATION_JSON) // Configura o sistema para sempre responder em formato JSON
@Consumes(MediaType.APPLICATION_JSON) // Configura o sistema para aceitar dados em formato JSON
public class SimulacaoResource {

    @Inject
    SimulacaoService service; // Injeta a camada de serviço onde estão as regras matemáticas

    @POST // Define que este método responde a requisições de criação (botão Execute do POST)
    public Response criarSimulacao(Simulacao simulacao) {
        try {
            // Pega o JSON enviado pela internet, passa pro Service calcular e salvar no banco
            Simulacao resultado = service.salvarEExecutar(simulacao);
            // Retorna o código HTTP 201 (Created) e devolve a tabela calculada no corpo da resposta
            return Response.status(Response.Status.CREATED).entity(resultado).build();
        } catch (IllegalArgumentException e) {
            // Se cair na nossa regra de validação (dados negativos), devolve o erro 400 (Bad Request)
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @GET // Define que este método responde a buscas por link
    @Path("/{id}") // A URL fica no estilo: /api/simulacoes/1
    public Response obtenerPorId(@PathParam("id") Long id) {
        Simulacao simulacao = service.buscarPorId(id); // Pede ao service buscar pelo ID informado
        if (simulacao == null) {
            // Se não encontrar nada no banco, retorna o famoso erro 404 (Not Found)
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        // Se encontrar, retorna HTTP 200 (OK) e entrega o objeto JSON
        return Response.ok(simulacao).build();
    }
}