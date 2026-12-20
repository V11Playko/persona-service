package com.bootcamp.persona.r2dbc.repository;

import com.bootcamp.persona.r2dbc.entity.PersonaEntity;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface PersonaR2dbcRepository extends ReactiveCrudRepository<PersonaEntity, Long>,
        ReactiveQueryByExampleExecutor<PersonaEntity> {

    Mono<PersonaEntity> findByCorreo(String correo);
}
