package com.isil.edu.pe.pedidos.reportes.service;

import com.isil.edu.pe.pedidos.reportes.client.PedidosRevisionClient;
import com.isil.edu.pe.pedidos.reportes.controller.dto.EstadisticasRevisionDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.RevisionPedidoDto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RevisionReporteService {

    private final PedidosRevisionClient pedidosRevisionClient;

    public RevisionReporteService(PedidosRevisionClient pedidosRevisionClient) {
        this.pedidosRevisionClient = pedidosRevisionClient;
    }

    public List<RevisionPedidoDto> listarRevisiones(String estado) {
        if (estado != null && !estado.isBlank()) {
            String normalizado = estado.trim().toUpperCase();
            if (!"PENDIENTE".equals(normalizado) && !"REVISADO".equals(normalizado)) {
                throw new IllegalArgumentException(
                        "Estado inválido: '" + estado + "'. Use PENDIENTE o REVISADO.");
            }
            return pedidosRevisionClient.obtenerRevisiones(normalizado);
        }
        return pedidosRevisionClient.obtenerRevisiones(null);
    }

    public EstadisticasRevisionDto obtenerEstadisticasRevisiones() {
        List<RevisionPedidoDto> todos = pedidosRevisionClient.obtenerRevisiones(null);
        long totalPedidos = todos.size();
        long totalRevisados = todos.stream().filter(RevisionPedidoDto::revisado).count();
        long totalPendientes = totalPedidos - totalRevisados;

        BigDecimal porcentajeRevisado = BigDecimal.ZERO;
        if (totalPedidos > 0) {
            porcentajeRevisado = BigDecimal.valueOf(totalRevisados)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalPedidos), 2, RoundingMode.HALF_UP);
        }

        return new EstadisticasRevisionDto(
                totalPedidos,
                totalRevisados,
                totalPendientes,
                porcentajeRevisado
        );
    }
}