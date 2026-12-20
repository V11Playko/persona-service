package com.bootcamp.persona.consumer;

import com.bootcamp.persona.consumer.dto.PersonasReporteRequest;
import com.bootcamp.persona.model.reporte.gateways.ReporteGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class ReporteRestConsumer implements ReporteGateway {

    private static final String PERSONAS_PATH = "/api/v1/reportes/{idBootcamp}/personas";

    private final WebClient client;

    public ReporteRestConsumer(@Qualifier("reporteWebClient") WebClient client) {
        this.client = client;
    }

    @Override
    public Mono<Void> actualizarPersonas(Long idBootcamp, int cantidadPersonas) {
        return client.put()
                .uri(PERSONAS_PATH, idBootcamp)
                .bodyValue(new PersonasReporteRequest(cantidadPersonas))
                .retrieve()
                .toBodilessEntity()
                .then()
                .doOnError(error -> log.error("No se pudo actualizar las personas del reporte del bootcamp {}", idBootcamp, error));
    }
}
