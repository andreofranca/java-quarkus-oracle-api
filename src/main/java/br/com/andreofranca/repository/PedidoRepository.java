package br.com.andreofranca.repository;

import br.com.andreofranca.dto.PedidoDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Optional;

/**
 * Repository = só acesso a dados.
 * SQL explícito e parametrizado: nada de concatenar entrada do usuário.
 * Em legado Oracle, SQL visível facilita tuning e leitura do plano.
 */
@ApplicationScoped
public class PedidoRepository {

    @Inject
    DataSource dataSource;

    public Optional<PedidoDTO> buscarPorId(Long id) {
        String sql = "SELECT id, cliente_id, valor, status FROM pedidos WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new PedidoDTO(
                        rs.getLong("id"),
                        rs.getLong("cliente_id"),
                        rs.getBigDecimal("valor"),
                        rs.getString("status")));
            }
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao buscar pedido", e);
        }
    }

    public PedidoDTO inserir(PedidoDTO dto) {
        String sql = "INSERT INTO pedidos (cliente_id, valor, status) VALUES (?, ?, 'PENDENTE')";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"ID"})) {
            ps.setLong(1, dto.clienteId());
            ps.setBigDecimal(2, dto.valor());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return buscarPorId(keys.getLong(1)).orElseThrow();
            }
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao inserir pedido", e);
        }
    }

    public void atualizarStatus(Long id, String status) {
        String sql = "UPDATE pedidos SET status = ? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao atualizar pedido", e);
        }
    }
}
