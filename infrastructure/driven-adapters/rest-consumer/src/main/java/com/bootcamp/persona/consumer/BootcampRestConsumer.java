package com.bootcamp.persona.consumer;

import com.bootcamp.persona.consumer.dto.PeriodoBootcampResponse;
import com.bootcamp.persona.model.bootcamp.PeriodoBootcamp;
import com.bootcamp.persona.model.bootcamp.gateways.BootcampGateway;
import com.bootcamp.persona.model.exception.BootcampServicioNoDisponibleException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import reactor.core.publisher.Flux;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BootcampRestConsumer implements BootcampGateway {

    private static final String PERIODOS_PATH = "/api/v1/bootcamps/periodos";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-uuuu");

    private final WebClient client;

    public BootcampRestConsumer(WebClient client) {
        this.client = client;
    }

    @Override
    public Flux<PeriodoBootcamp> consultarPeriodos(List<Long> idsBootcamp) {
        String ids = idsBootcamp.stream().map(String::valueOf).collect(Collectors.joining(","));
        return client.get()
                .uri(uri -> uri.path(PERIODOS_PATH).queryParam("ids", ids).build())
                .retrieve()
                .bodyToFlux(PeriodoBootcampResponse.class)
                .map(periodo -> new PeriodoBootcamp(periodo.getId(),
                        LocalDate.parse(periodo.getFechaLanzamiento(), FORMATO_FECHA), periodo.getDuracion()))
                .doOnError(error -> log.error("Fallo al consultar los periodos de los bootcamps en bootcamp-service", error))
                .onErrorMap(WebClientException.class, error -> new BootcampServicioNoDisponibleException());
    }
}
