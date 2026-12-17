package com.isil.edu.pe.pedidos.reportes.controller.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RevisionPedidoDto(
        Long pedidoId,
        String cliente,
        String productoCodigo,
        BigDecimal total,
        boolean revisado,
        String observacion,
        LocalDateTime fechaRevision
) {
}