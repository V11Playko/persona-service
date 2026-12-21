package com.bootcamp.persona.model.inscripcion.gateways;

import com.bootcamp.persona.model.inscripcion.ConteoBootcamp;
import com.bootcamp.persona.model.inscripcion.Inscripcion;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface InscripcionRepository {
    Flux<Long> findIdsBootcampByPersona(Long idPersona);

    // Guarda todas las inscripciones o ninguna
    Mono<Void> saveAll(List<Inscripcion> inscripciones);

    Mono<Long> countByIdBootcamp(Long idBootcamp);

    // Cantidad de personas por bootcamp, de mayor a menor (desempata el id menor)
    Flux<ConteoBootcamp> contarPorBootcamp();

    Flux<Long> findIdsPersonaByBootcamp(Long idBootcamp);
}
