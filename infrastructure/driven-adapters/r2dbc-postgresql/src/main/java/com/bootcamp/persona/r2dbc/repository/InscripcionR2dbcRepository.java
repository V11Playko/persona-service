package com.bootcamp.persona.r2dbc.repository;

import com.bootcamp.persona.r2dbc.entity.InscripcionEntity;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface InscripcionR2dbcRepository extends ReactiveCrudRepository<InscripcionEntity, Long>,
        ReactiveQueryByExampleExecutor<InscripcionEntity> {

    Flux<InscripcionEntity> findByIdPersona(Long idPersona);

    Flux<InscripcionEntity> findByIdBootcamp(Long idBootcamp);

    Mono<Long> countByIdBootcamp(Long idBootcamp);
}
