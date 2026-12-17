package com.isil.pe.controller.dto;

import java.time.LocalDateTime;

public record RevisionRegistradaDto(
        Long pedidoId,
        boolean revisado,
        String observacion,
        LocalDateTime fechaRevision
) {
}