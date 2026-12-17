package com.isil.pe.repository;

import com.isil.pe.controller.dto.PedidoRevisionDetalleDto;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class PedidoRevisionJdbcRepository {

    private final JdbcClient jdbcClient;

    public PedidoRevisionJdbcRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public boolean existePedido(Long pedidoId) {
        Integer count = jdbcClient.sql("SELECT COUNT(1) FROM pedido WHERE id = :pedidoId")
                .param("pedidoId", pedidoId)
                .query(Integer.class)
                .single();
        return count != null && count > 0;
    }

    /**
     * Actualización condicional atómica: solo marca revisado=true si estaba en false.
     * Retorna 1 si actualizó, 0 si ya estaba revisado (concurrencia o duplicado).
     */
    public int marcarPedidoComoRevisadoSiPendiente(Long pedidoId) {
        return jdbcClient.sql("UPDATE pedido SET revisado = TRUE WHERE id = :pedidoId AND revisado = FALSE")
                .param("pedidoId", pedidoId)
                .update();
    }

    public void insertarRevision(Long pedidoId, String observacion, LocalDateTime fechaRevision) {
        jdbcClient.sql("""
                INSERT INTO pedido_revision (pedido_id, observacion, fecha_revision)
                VALUES (:pedidoId, :observacion, :fechaRevision)
                """)
                .param("pedidoId", pedidoId)
                .param("observacion", observacion)
                .param("fechaRevision", Timestamp.valueOf(fechaRevision))
                .update();
    }

    public List<PedidoRevisionDetalleDto> listarRevisiones(Boolean filtroRevisado) {
        StringBuilder sql = new StringBuilder("""
                SELECT p.id AS pedido_id,
                       p.cliente,
                       p.producto_codigo,
                       p.total,
                       p.revisado,
                       r.observacion,
                       r.fecha_revision
                FROM pedido p
                LEFT JOIN pedido_revision r ON r.pedido_id = p.id
                """);

        if (filtroRevisado != null) {
            sql.append(" WHERE p.revisado = :revisado ");
        }
        sql.append(" ORDER BY p.id ASC ");

        var query = jdbcClient.sql(sql.toString());
        if (filtroRevisado != null) {
            query = query.param("revisado", filtroRevisado);
        }

        return query.query((rs, rowNum) -> {
            Timestamp ts = rs.getTimestamp("fecha_revision");
            return new PedidoRevisionDetalleDto(
                    rs.getLong("pedido_id"),
                    rs.getString("cliente"),
                    rs.getString("producto_codigo"),
                    rs.getBigDecimal("total"),
                    rs.getBoolean("revisado"),
                    rs.getString("observacion"),
                    ts != null ? ts.toLocalDateTime() : null
            );
        }).list();
    }
}