package br.com.andreofranca.service;

import br.com.andreofranca.dto.PedidoDTO;
import br.com.andreofranca.exception.RegraNegocioException;
import br.com.andreofranca.repository.PedidoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/**
 * Service = onde a regra de negócio mora.
 * A transação abre e fecha aqui: ou tudo grava, ou nada grava.
 */
@ApplicationScoped
public class PedidoService {

    @Inject
    PedidoRepository repository;

    public PedidoDTO buscar(Long id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("Pedido não encontrado."));
    }

    @Transactional
    public PedidoDTO criar(PedidoDTO dto) {
        if (dto.valor() == null || dto.valor().signum() <= 0) {
            throw new RegraNegocioException("Valor do pedido deve ser positivo.");
        }
        return repository.inserir(dto);
    }

    @Transactional
    public PedidoDTO baixar(Long id) {
        PedidoDTO atual = buscar(id);
        if (!"PENDENTE".equals(atual.status())) {
            // Idempotência na prática: baixar de novo não duplica efeito,
            // devolve o estado atual com erro de regra claro para o cliente.
            throw new RegraNegocioException("Pedido não está pendente.");
        }
        repository.atualizarStatus(id, "BAIXADO");
        return buscar(id);
    }
}
