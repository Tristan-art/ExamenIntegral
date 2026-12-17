package com.isil.edu.pe.pedidos.reportes.client;

import com.isil.edu.pe.pedidos.reportes.controller.dto.RevisionPedidoDto;
import com.isil.edu.pe.pedidos.reportes.exception.PedidosServiceNoDisponibleException;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class PedidosRevisionClient {

    private final RestClient restClient;

    public PedidosRevisionClient(
            RestClient.Builder builder,
            @Value("${pedidos.api.base-url:http://localhost:8085}") String baseUrl,
            @Value("${pedidos.api.connect-timeout-ms:2000}") int connectTimeoutMs,
            @Value("${pedidos.api.read-timeout-ms:3000}") int readTimeoutMs) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        this.restClient = builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public List<RevisionPedidoDto> obtenerRevisiones(String estado) {
        String uri = UriComponentsBuilder.fromPath("/api/v1/pedidos/revisiones")
                .queryParamIfPresent("estado",
                        (estado != null && !estado.isBlank())
                                ? java.util.Optional.of(estado.trim())
                                : java.util.Optional.empty())
                .toUriString();

        try {
            List<RevisionPedidoDto> response = restClient.get()
                    .uri(uri)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        throw new RestClientResponseException(
                                "Error de cliente al consultar pedidos-service",
                                res.getStatusCode(),
                                res.getStatusText(),
                                res.getHeaders(),
                                res.getBody().readAllBytes(),
                                null
                        );
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        throw new PedidosServiceNoDisponibleException(
                                "pedidos-service respondió con error de servidor: " + res.getStatusCode(),
                                null
                        );
                    })
                    .body(new ParameterizedTypeReference<List<RevisionPedidoDto>>() {});

            return response != null ? response : List.of();
        } catch (RestClientResponseException e) {
            throw e;
        } catch (RestClientException e) {
            throw new PedidosServiceNoDisponibleException(
                    "No se pudo comunicar con pedidos-service para obtener revisiones.", e);
        }
    }
}