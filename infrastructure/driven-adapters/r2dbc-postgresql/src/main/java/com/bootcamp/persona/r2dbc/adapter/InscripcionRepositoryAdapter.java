package com.bootcamp.persona.r2dbc.adapter;

import com.bootcamp.persona.model.inscripcion.ConteoBootcamp;
import com.bootcamp.persona.model.inscripcion.Inscripcion;
import com.bootcamp.persona.model.inscripcion.gateways.InscripcionRepository;
import com.bootcamp.persona.r2dbc.entity.InscripcionEntity;
import com.bootcamp.persona.r2dbc.helper.ReactiveAdapterOperations;
import com.bootcamp.persona.r2dbc.repository.InscripcionR2dbcRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
public class InscripcionRepositoryAdapter extends ReactiveAdapterOperations<Inscripcion, InscripcionEntity, Long, InscripcionR2dbcRepository>
        implements InscripcionRepository {

    private final TransactionalOperator transactionalOperator;
    private final DatabaseClient databaseClient;

    public InscripcionRepositoryAdapter(InscripcionR2dbcRepository repository, ObjectMapper mapper,
                                        TransactionalOperator transactionalOperator, DatabaseClient databaseClient) {
        super(repository, mapper, entity -> mapper.map(entity, Inscripcion.class));
        this.transactionalOperator = transactionalOperator;
        this.databaseClient = databaseClient;
    }

    @Override
    public Flux<Long> findIdsBootcampByPersona(Long idPersona) {
        return repository.findByIdPersona(idPersona).map(InscripcionEntity::getIdBootcamp);
    }

    @Override
    public Mono<Long> countByIdBootcamp(Long idBootcamp) {
        return repository.countByIdBootcamp(idBootcamp);
    }

    @Override
    public Flux<ConteoBootcamp> contarPorBootcamp() {
        return databaseClient.sql("SELECT id_bootcamp, COUNT(*) AS total FROM bootcamp_persona "
                        + "GROUP BY id_bootcamp ORDER BY total DESC, id_bootcamp ASC")
                .map((fila, metadatos) -> new ConteoBootcamp(fila.get("id_bootcamp", Long.class), fila.get("total", Long.class)))
                .all();
    }

    @Override
    public Flux<Long> findIdsPersonaByBootcamp(Long idBootcamp) {
        return repository.findByIdBootcamp(idBootcamp).map(InscripcionEntity::getIdPersona);
    }

    // En una transaccion: si falla una inscripcion no queda ninguna guardada
    @Override
    public Mono<Void> saveAll(List<Inscripcion> inscripciones) {
        return transactionalOperator.transactional(saveAllEntities(Flux.fromIterable(inscripciones)).then());
    }
}
