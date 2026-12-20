package com.bootcamp.persona.model.persona.gateways;

import com.bootcamp.persona.model.persona.Persona;
import reactor.core.publisher.Mono;

public interface PersonaRepository {
    Mono<Persona> save(Persona persona);

    Mono<Persona> findByCorreo(String correo);
}
