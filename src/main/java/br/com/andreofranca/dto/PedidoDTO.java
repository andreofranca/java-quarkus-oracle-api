package br.com.andreofranca.dto;

import java.math.BigDecimal;

/**
 * DTO = contrato público da API.
 * A estrutura da tabela pode mudar sem quebrar quem consome o serviço.
 */
public record PedidoDTO(
        Long id,
        Long clienteId,
        BigDecimal valor,
        String status
) {
}
