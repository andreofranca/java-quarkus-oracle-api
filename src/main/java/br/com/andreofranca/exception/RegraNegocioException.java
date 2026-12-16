package br.com.andreofranca.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

/**
 * Erro de regra de negócio: mensagem clara para o cliente (422),
 * sem vazar detalhe interno. Erro técnico segue outro caminho (500 + log).
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }

    @Provider
    public static class Mapper implements ExceptionMapper<RegraNegocioException> {
        @Override
        public Response toResponse(RegraNegocioException e) {
            return Response.status(422)
                    .entity(Map.of("erro", e.getMessage()))
                    .build();
        }
    }
}
