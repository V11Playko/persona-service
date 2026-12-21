package com.bootcamp.persona.usecase.inscripcion;

import com.bootcamp.persona.model.bootcamp.PeriodoBootcamp;
import com.bootcamp.persona.model.bootcamp.gateways.BootcampGateway;
import com.bootcamp.persona.model.exception.BootcampNoExisteException;
import com.bootcamp.persona.model.exception.BootcampsRepetidosException;
import com.bootcamp.persona.model.exception.BootcampsRequeridosException;
import com.bootcamp.persona.model.exception.ChoqueFechasException;
import com.bootcamp.persona.model.exception.LimiteInscripcionesException;
import com.bootcamp.persona.model.exception.PersonaNoExisteException;
import com.bootcamp.persona.model.exception.YaInscritoException;
import com.bootcamp.persona.model.exception.SinInscripcionesException;
import com.bootcamp.persona.model.inscripcion.BootcampInscritos;
import com.bootcamp.persona.model.inscripcion.ConteoBootcamp;
import com.bootcamp.persona.model.inscripcion.Inscripcion;
import com.bootcamp.persona.model.inscripcion.gateways.InscripcionRepository;
import com.bootcamp.persona.model.persona.Persona;
import com.bootcamp.persona.model.persona.gateways.PersonaRepository;
import com.bootcamp.persona.model.reporte.gateways.ReporteGateway;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;
import reactor.util.context.ContextView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class InscripcionUseCase {

    private static final int MAX_INSCRIPCIONES = 5;

    private final PersonaRepository personaRepository;
    private final InscripcionRepository inscripcionRepository;
    private final BootcampGateway bootcampGateway;
    private final ReporteGateway reporteGateway;

    // HU07: inscribe a la persona en uno o varios bootcamps
    public Mono<Void> inscribir(String correo, List<Long> idsBootcamp) {
        return Mono.fromCallable(() -> validarLista(idsBootcamp))
                .flatMap(ids -> buscarPersona(correo)
                        .flatMap(persona -> inscripcionRepository.findIdsBootcampByPersona(persona.getId())
                                .collectList()
                                .flatMap(actuales -> validarEInscribir(persona, actuales, ids))));
    }

    // Bootcamps en los que la persona esta inscrita
    public Mono<List<Long>> consultar(String correo) {
        return buscarPersona(correo)
                .flatMap(persona -> inscripcionRepository.findIdsBootcampByPersona(persona.getId()).collectList());
    }

    // HU09: bootcamp con mas personas inscritas, ignorando los que ya fueron eliminados
    public Mono<BootcampInscritos> consultarMasInscrito() {
        return inscripcionRepository.contarPorBootcamp()
                .collectList()
                .flatMap(conteos -> conteos.isEmpty()
                        ? Mono.<BootcampInscritos>error(new SinInscripcionesException())
                        : primeroExistente(conteos));
    }

    private Mono<BootcampInscritos> primeroExistente(List<ConteoBootcamp> conteos) {
        return bootcampGateway.consultarPeriodos(conteos.stream().map(ConteoBootcamp::getIdBootcamp).toList())
                .map(PeriodoBootcamp::getIdBootcamp)
                .collect(Collectors.toSet())
                .flatMap(existentes -> conteos.stream()
                        .filter(conteo -> existentes.contains(conteo.getIdBootcamp()))
                        .findFirst()
                        .map(conteo -> personasDe(conteo.getIdBootcamp()))
                        .orElseGet(() -> Mono.error(new SinInscripcionesException())));
    }

    private Mono<BootcampInscritos> personasDe(Long idBootcamp) {
        return inscripcionRepository.findIdsPersonaByBootcamp(idBootcamp)
                .collectList()
                .flatMap(ids -> personaRepository.findAllByIds(ids).collectList())
                .map(personas -> new BootcampInscritos(idBootcamp, personas));
    }

    private Mono<Void> validarEInscribir(Persona persona, List<Long> actuales, List<Long> nuevos) {
        if (nuevos.stream().anyMatch(actuales::contains)) {
            return Mono.error(new YaInscritoException());
        }
        if (actuales.size() + nuevos.size() > MAX_INSCRIPCIONES) {
            return Mono.error(new LimiteInscripcionesException());
        }
        List<Long> todos = new ArrayList<>(actuales);
        todos.addAll(nuevos);
        return bootcampGateway.consultarPeriodos(todos)
                .collectList()
                .flatMap(periodos -> {
                    if (!existenTodos(periodos, nuevos)) {
                        return Mono.error(new BootcampNoExisteException());
                    }
                    if (hayChoque(periodos)) {
                        return Mono.error(new ChoqueFechasException());
                    }
                    List<Inscripcion> inscripciones = nuevos.stream()
                            .map(idBootcamp -> Inscripcion.builder()
                                    .idPersona(persona.getId())
                                    .idBootcamp(idBootcamp)
                                    .build())
                            .toList();
                    return inscripcionRepository.saveAll(inscripciones)
                            .then(Mono.<Void>deferContextual(contexto -> {
                                actualizarReportesEnSegundoPlano(nuevos, contexto);
                                return Mono.empty();
                            }));
                });
    }

    // HU08: se informa el total de inscritos de cada bootcamp en otro hilo; si falla, la inscripcion no se afecta
    private void actualizarReportesEnSegundoPlano(List<Long> idsBootcamp, ContextView contexto) {
        Flux.fromIterable(idsBootcamp)
                .concatMap(id -> inscripcionRepository.countByIdBootcamp(id)
                        .flatMap(total -> reporteGateway.actualizarPersonas(id, total.intValue()))
                        .onErrorResume(error -> Mono.empty()))
                .onErrorResume(error -> Flux.empty())
                .contextWrite(contexto)
                .subscribeOn(Schedulers.boundedElastic())
                .subscribe();
    }

    private Mono<Persona> buscarPersona(String correo) {
        return personaRepository.findByCorreo(correo)
                .switchIfEmpty(Mono.error(new PersonaNoExisteException()));
    }

    private List<Long> validarLista(List<Long> idsBootcamp) {
        if (idsBootcamp == null || idsBootcamp.isEmpty()) {
            throw new BootcampsRequeridosException();
        }
        if (idsBootcamp.stream().distinct().count() != idsBootcamp.size()) {
            throw new BootcampsRepetidosException();
        }
        return idsBootcamp;
    }

    private boolean existenTodos(List<PeriodoBootcamp> periodos, List<Long> idsNuevos) {
        List<Long> encontrados = periodos.stream().map(PeriodoBootcamp::getIdBootcamp).toList();
        return encontrados.containsAll(idsNuevos);
    }

    // Ordenados por fecha de inicio, basta comparar cada bootcamp con el siguiente
    private boolean hayChoque(List<PeriodoBootcamp> periodos) {
        List<PeriodoBootcamp> ordenados = periodos.stream()
                .sorted(Comparator.comparing(PeriodoBootcamp::getInicio))
                .toList();
        for (int i = 1; i < ordenados.size(); i++) {
            if (ordenados.get(i).getInicio().isBefore(ordenados.get(i - 1).fin())) {
                return true;
            }
        }
        return false;
    }
}
