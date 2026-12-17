package com.isil.pe.service;

import com.isil.pe.controller.dto.PedidoRevisionDetalleDto;
import com.isil.pe.controller.dto.RevisionRegistradaDto;
import com.isil.pe.exception.PedidoException;
import com.isil.pe.exception.PedidoNoEncontradoException;
import com.isil.pe.exception.RevisionDuplicadaException;
import com.isil.pe.repository.PedidoRevisionJdbcRepository;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoRevisionService {

    private final PedidoRevisionJdbcRepository revisionRepository;

    public PedidoRevisionService(PedidoRevisionJdbcRepository revisionRepository) {
        this.revisionRepository = revisionRepository;
    }

    @Transactional
    public RevisionRegistradaDto registrarRevision(Long pedidoId, String observacion) {
        if (pedidoId == null || pedidoId <= 0) {
            throw new PedidoException("El ID del pedido debe ser un número positivo.");
        }
        if (observacion == null || observacion.isBlank()) {
            throw new PedidoException("La observación es obligatoria y no puede estar vacía.");
        }

        String observacionLimpia = observacion.trim();
        if (observacionLimpia.length() > 500) {
            throw new PedidoException("La observación no puede exceder los 500 caracteres.");
        }

        if (!revisionRepository.existePedido(pedidoId)) {
            throw new PedidoNoEncontradoException("No existe un pedido con ID: " + pedidoId);
        }

        int filasActualizadas = revisionRepository.marcarPedidoComoRevisadoSiPendiente(pedidoId);
        if (filasActualizadas == 0) {
            throw new RevisionDuplicadaException("El pedido con ID " + pedidoId + " ya fue revisado previamente.");
        }

        LocalDateTime fechaRevision = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        revisionRepository.insertarRevision(pedidoId, observacionLimpia, fechaRevision);

        return new RevisionRegistradaDto(pedidoId, true, observacionLimpia, fechaRevision);
    }

    @Transactional(readOnly = true)
    public List<PedidoRevisionDetalleDto> consultarRevisiones(String estado) {
        Boolean filtroRevisado;
        if (estado == null || estado.isBlank()) {
            filtroRevisado = null;
        } else if ("PENDIENTE".equalsIgnoreCase(estado.trim())) {
            filtroRevisado = Boolean.FALSE;
        } else if ("REVISADO".equalsIgnoreCase(estado.trim())) {
            filtroRevisado = Boolean.TRUE;
        } else {
            throw new PedidoException("Estado inválido: '" + estado + "'. Valores permitidos: PENDIENTE, REVISADO.");
        }

        return revisionRepository.listarRevisiones(filtroRevisado);
    }
}