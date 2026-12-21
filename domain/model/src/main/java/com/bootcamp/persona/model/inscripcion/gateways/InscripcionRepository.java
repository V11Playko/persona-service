package com.bootcamp.persona.model.inscripcion.gateways;

import com.bootcamp.persona.model.inscripcion.ConteoBootcamp;
import com.bootcamp.persona.model.inscripcion.Inscripcion;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface InscripcionRepository {
    // Ids de los bootcamps en los que la persona ya esta inscrita
    Flux<Long> findIdsBootcampByPersona(Long idPersona);

    // Guarda todas las inscripciones o ninguna
    Mono<Void> saveAll(List<Inscripcion> inscripciones);

    // Total de personas inscritas en el bootcamp
    Mono<Long> countByIdBootcamp(Long idBootcamp);

    // Cantidad de personas por bootcamp, de mayor a menor (desempata el id menor)
    Flux<ConteoBootcamp> contarPorBootcamp();

    // Ids de las personas inscritas en el bootcamp
    Flux<Long> findIdsPersonaByBootcamp(Long idBootcamp);
}
