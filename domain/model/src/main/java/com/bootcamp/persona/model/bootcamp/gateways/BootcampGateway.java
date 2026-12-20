package com.bootcamp.persona.model.bootcamp.gateways;

import com.bootcamp.persona.model.bootcamp.PeriodoBootcamp;
import reactor.core.publisher.Flux;

import java.util.List;

public interface BootcampGateway {
    // Fecha de lanzamiento y duracion de los bootcamps que existan entre los ids pedidos
    Flux<PeriodoBootcamp> consultarPeriodos(List<Long> idsBootcamp);
}
