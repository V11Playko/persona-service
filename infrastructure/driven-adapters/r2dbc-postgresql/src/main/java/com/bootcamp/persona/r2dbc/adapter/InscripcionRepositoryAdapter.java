package com.bootcamp.persona.r2dbc.adapter;

import com.bootcamp.persona.model.inscripcion.Inscripcion;
import com.bootcamp.persona.model.inscripcion.gateways.InscripcionRepository;
import com.bootcamp.persona.r2dbc.entity.InscripcionEntity;
import com.bootcamp.persona.r2dbc.helper.ReactiveAdapterOperations;
import com.bootcamp.persona.r2dbc.repository.InscripcionR2dbcRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
public class InscripcionRepositoryAdapter extends ReactiveAdapterOperations<Inscripcion, InscripcionEntity, Long, InscripcionR2dbcRepository>
        implements InscripcionRepository {

    private final TransactionalOperator transactionalOperator;

    public InscripcionRepositoryAdapter(InscripcionR2dbcRepository repository, ObjectMapper mapper,
                                        TransactionalOperator transactionalOperator) {
        super(repository, mapper, entity -> mapper.map(entity, Inscripcion.class));
        this.transactionalOperator = transactionalOperator;
    }

    @Override
    public Flux<Long> findIdsBootcampByPersona(Long idPersona) {
        return repository.findByIdPersona(idPersona).map(InscripcionEntity::getIdBootcamp);
    }

    @Override
    public Mono<Long> countByIdBootcamp(Long idBootcamp) {
        return repository.countByIdBootcamp(idBootcamp);
    }

    // En una transaccion: si falla una inscripcion no queda ninguna guardada
    @Override
    public Mono<Void> saveAll(List<Inscripcion> inscripciones) {
        return transactionalOperator.transactional(saveAllEntities(Flux.fromIterable(inscripciones)).then());
    }
}
