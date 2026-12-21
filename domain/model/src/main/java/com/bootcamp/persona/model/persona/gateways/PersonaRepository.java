package com.bootcamp.persona.model.persona.gateways;

import com.bootcamp.persona.model.persona.Persona;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface PersonaRepository {
    Mono<Persona> save(Persona persona);

    Mono<Persona> findByCorreo(String correo);

    Flux<Persona> findAllByIds(List<Long> ids);
}
