package com.bootcamp.persona.r2dbc.adapter;

import com.bootcamp.persona.model.exception.PersonaYaExisteException;
import com.bootcamp.persona.model.persona.Persona;
import com.bootcamp.persona.model.persona.gateways.PersonaRepository;
import com.bootcamp.persona.r2dbc.entity.PersonaEntity;
import com.bootcamp.persona.r2dbc.helper.ReactiveAdapterOperations;
import com.bootcamp.persona.r2dbc.repository.PersonaR2dbcRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
public class PersonaRepositoryAdapter extends ReactiveAdapterOperations<Persona, PersonaEntity, Long, PersonaR2dbcRepository>
        implements PersonaRepository {

    public PersonaRepositoryAdapter(PersonaR2dbcRepository repository, ObjectMapper mapper) {
        super(repository, mapper, entity -> mapper.map(entity, Persona.class));
    }

    // Si dos peticiones llegan a la vez, la restriccion UNIQUE de correo evita el duplicado
    @Override
    public Mono<Persona> save(Persona persona) {
        return super.save(persona)
                .onErrorMap(DuplicateKeyException.class, error -> new PersonaYaExisteException());
    }

    @Override
    public Flux<Persona> findAllByIds(List<Long> ids) {
        return repository.findAllById(ids).map(this::toEntity);
    }

    @Override
    public Mono<Persona> findByCorreo(String correo) {
        return repository.findByCorreo(correo).map(this::toEntity);
    }
}
