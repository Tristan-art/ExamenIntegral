package com.isil.edu.pe.spedidos.client.supervision;

import com.isil.edu.pe.spedidos.client.supervision.dto.EstadisticasRevisionResponse;
import com.isil.edu.pe.spedidos.client.supervision.dto.RevisionPedidoItemDto;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class SupervisionGatewayClient {

    private static final Logger log = LoggerFactory.getLogger(SupervisionGatewayClient.class);

    private final RestClient gatewayClient;

    public SupervisionGatewayClient(@Qualifier("pedidosGatewayClient") RestClient gatewayClient) {
        this.gatewayClient = gatewayClient;
    }

    public List<RevisionPedidoItemDto> listarRevisiones(String estado) {
        String uri = UriComponentsBuilder.fromPath("/api/v1/reportes/revisiones")
                .queryParamIfPresent("estado",
                        (estado != null && !estado.isBlank())
                                ? java.util.Optional.of(estado.trim().toUpperCase())
                                : java.util.Optional.empty())
                .toUriString();

        try {
            List<RevisionPedidoItemDto> items = gatewayClient.get()
                    .uri(uri)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<RevisionPedidoItemDto>>() {});
            return items != null ? items : List.of();
        } catch (RestClientResponseException ex) {
            int code = ex.getStatusCode().value();
            log.warn("Error al consultar revisiones vía Gateway ({}): status={}", uri, code);
            if (code == 400) {
                throw new SupervisionApiException(400, "El filtro de estado indicado no es válido.", ex);
            }
            throw new SupervisionApiException(503,
                    "No se pudo obtener el listado de supervisión en este momento.", ex);
        } catch (RestClientException ex) {
            log.error("Fallo de comunicación al listar revisiones vía Gateway: {}", uri, ex);
            throw new SupervisionApiException(503,
                    "El servicio de supervisión o reportes no está disponible.", ex);
        }
    }

    public EstadisticasRevisionResponse obtenerEstadisticas() {
        String uri = "/api/v1/reportes/estadisticas/revisiones";
        try {
            EstadisticasRevisionResponse stats = gatewayClient.get()
                    .uri(uri)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(EstadisticasRevisionResponse.class);
            if (stats == null) {
                throw new SupervisionApiException(503, "No se recibió resumen de revisiones.");
            }
            return stats;
        } catch (RestClientResponseException ex) {
            int code = ex.getStatusCode().value();
            log.warn("Error al consultar estadísticas vía Gateway: status={}", code);
            throw new SupervisionApiException(503,
                    "No se pudo obtener el resumen de revisiones en este momento.", ex);
        } catch (RestClientException ex) {
            log.error("Fallo de comunicación al obtener estadísticas vía Gateway", ex);
            throw new SupervisionApiException(503,
                    "El servicio de supervisión o reportes no está disponible.", ex);
        }
    }

    public void registrarRevision(Long pedidoId, String observacion) {
        String uri = "/api/v1/pedidos/" + pedidoId + "/revisiones";
        try {
            gatewayClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(Map.of("observacion", observacion != null ? observacion : ""))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException ex) {
            int code = ex.getStatusCode().value();
            log.warn("Error al registrar revisión para pedido {} vía Gateway: status={}", pedidoId, code);
            if (code == 400) {
                throw new SupervisionApiException(400,
                        "Verifique el ID del pedido y la observación antes de registrar la revisión.", ex);
            }
            if (code == 404) {
                throw new SupervisionApiException(404,
                        "El pedido indicado no existe.", ex);
            }
            if (code == 409) {
                throw new SupervisionApiException(409,
                        "Este pedido ya fue revisado anteriormente y no admite una segunda revisión.", ex);
            }
            throw new SupervisionApiException(503,
                    "No se pudo registrar la revisión porque un servicio dependiente no responde.", ex);
        } catch (RestClientException ex) {
            log.error("Fallo de comunicación al registrar revisión para pedido {}", pedidoId, ex);
            throw new SupervisionApiException(503,
                    "No se pudo registrar la revisión porque el servicio no está disponible.", ex);
        }
    }
}
