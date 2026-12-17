package com.isil.edu.pe.pedidos.reportes.controller;

import com.isil.edu.pe.pedidos.reportes.controller.dto.EstadisticasRevisionDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.RevisionPedidoDto;
import com.isil.edu.pe.pedidos.reportes.exception.PedidosServiceNoDisponibleException;
import com.isil.edu.pe.pedidos.reportes.service.RevisionReporteService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientResponseException;

@RestController
public class RevisionReporteController {

    private final RevisionReporteService revisionReporteService;

    public RevisionReporteController(RevisionReporteService revisionReporteService) {
        this.revisionReporteService = revisionReporteService;
    }

    @GetMapping(value = "/api/v1/pedidos/revisiones", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<RevisionPedidoDto> listarRevisiones(
            @RequestParam(name = "estado", required = false) String estado) {
        return revisionReporteService.listarRevisiones(estado);
    }

    @GetMapping(value = "/api/v1/estadisticas/revisiones", produces = MediaType.APPLICATION_JSON_VALUE)
    public EstadisticasRevisionDto obtenerEstadisticasRevisiones() {
        return revisionReporteService.obtenerEstadisticasRevisiones();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ProblemDetail> manejarEstadoInvalido(IllegalArgumentException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(pd);
    }

    @ExceptionHandler(RestClientResponseException.class)
    ResponseEntity<ProblemDetail> manejarErrorDesdePedidos(RestClientResponseException ex) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.BAD_GATEWAY;
        }
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status,
                "Error devuelto por pedidos-service: " + ex.getStatusText());
        return ResponseEntity.status(status).body(pd);
    }

    @ExceptionHandler(PedidosServiceNoDisponibleException.class)
    ResponseEntity<ProblemDetail> manejarServicioNoDisponible(PedidosServiceNoDisponibleException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                "pedidos-service no está disponible en este momento."
        );
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(pd);
    }
}