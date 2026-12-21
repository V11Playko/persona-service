package com.bootcamp.persona.model.bootcamp.gateways;

import com.bootcamp.persona.model.bootcamp.PeriodoBootcamp;
import reactor.core.publisher.Flux;

import java.util.List;

public interface BootcampGateway {
    Flux<PeriodoBootcamp> consultarPeriodos(List<Long> idsBootcamp);
}
