package com.bootcamp.persona.usecase.inscripcion;

import com.bootcamp.persona.model.bootcamp.PeriodoBootcamp;
import com.bootcamp.persona.model.bootcamp.gateways.BootcampGateway;
import com.bootcamp.persona.model.exception.BootcampNoExisteException;
import com.bootcamp.persona.model.exception.BootcampServicioNoDisponibleException;
import com.bootcamp.persona.model.exception.BootcampsRepetidosException;
import com.bootcamp.persona.model.exception.BootcampsRequeridosException;
import com.bootcamp.persona.model.exception.ChoqueFechasException;
import com.bootcamp.persona.model.exception.LimiteInscripcionesException;
import com.bootcamp.persona.model.exception.PersonaNoExisteException;
import com.bootcamp.persona.model.exception.YaInscritoException;
import com.bootcamp.persona.model.inscripcion.Inscripcion;
import com.bootcamp.persona.model.inscripcion.gateways.InscripcionRepository;
import com.bootcamp.persona.model.persona.Persona;
import com.bootcamp.persona.model.persona.gateways.PersonaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InscripcionUseCaseTest {

    private static final String CORREO = "ana@correo.com";

    @Mock
    private PersonaRepository personaRepository;

    @Mock
    private InscripcionRepository inscripcionRepository;

    @Mock
    private BootcampGateway bootcampGateway;

    @Captor
    private ArgumentCaptor<List<Inscripcion>> inscripcionesCaptor;

    @InjectMocks
    private InscripcionUseCase inscripcionUseCase;

    private Persona persona() {
        return Persona.builder().id(7L).nombre("Ana").correo(CORREO).edad(25).build();
    }

    private PeriodoBootcamp periodo(Long id, String inicio, int duracion) {
        return new PeriodoBootcamp(id, LocalDate.parse(inicio), duracion);
    }

    private void personaConInscritos(Long... idsBootcamp) {
        when(personaRepository.findByCorreo(CORREO)).thenReturn(Mono.just(persona()));
        when(inscripcionRepository.findIdsBootcampByPersona(7L)).thenReturn(Flux.just(idsBootcamp));
    }

    @Test
    void inscribir_deberiaGuardarLasInscripciones_cuandoNoHayChoque() {
        personaConInscritos(1L);
        when(bootcampGateway.consultarPeriodos(List.of(1L, 2L, 3L))).thenReturn(Flux.just(
                periodo(1L, "2027-01-01", 30), periodo(2L, "2027-02-01", 30), periodo(3L, "2027-03-05", 10)));
        when(inscripcionRepository.saveAll(any())).thenReturn(Mono.empty());

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(2L, 3L))).verifyComplete();

        verify(inscripcionRepository).saveAll(inscripcionesCaptor.capture());
        assertEquals(List.of(2L, 3L), inscripcionesCaptor.getValue().stream().map(Inscripcion::getIdBootcamp).toList());
        assertEquals(7L, inscripcionesCaptor.getValue().get(0).getIdPersona());
    }

    @Test
    void inscribir_deberiaPermitirBootcampsSeguidos_cuandoUnoEmpiezaElDiaQueTerminaElOtro() {
        personaConInscritos();
        // el primero ocupa del 1 al 30 de enero; el segundo empieza el 31
        when(bootcampGateway.consultarPeriodos(List.of(1L, 2L))).thenReturn(Flux.just(
                periodo(1L, "2027-01-01", 30), periodo(2L, "2027-01-31", 30)));
        when(inscripcionRepository.saveAll(any())).thenReturn(Mono.empty());

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(1L, 2L))).verifyComplete();
    }

    @Test
    void inscribir_deberiaFallar_cuandoLosBootcampsNuevosSeSolapan() {
        personaConInscritos();
        when(bootcampGateway.consultarPeriodos(List.of(1L, 2L))).thenReturn(Flux.just(
                periodo(1L, "2027-01-01", 30), periodo(2L, "2027-01-30", 30)));

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(1L, 2L)))
                .expectError(ChoqueFechasException.class)
                .verify();

        verify(inscripcionRepository, never()).saveAll(any());
    }

    @Test
    void inscribir_deberiaFallar_cuandoUnBootcampNuevoChocaConUnoYaInscrito() {
        personaConInscritos(1L);
        when(bootcampGateway.consultarPeriodos(List.of(1L, 2L))).thenReturn(Flux.just(
                periodo(1L, "2027-01-01", 90), periodo(2L, "2027-02-15", 10)));

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(2L)))
                .expectError(ChoqueFechasException.class)
                .verify();

        verify(inscripcionRepository, never()).saveAll(any());
    }

    @Test
    void inscribir_deberiaDetectarElChoque_aunqueUnBootcampLargoCubraAOtrosDosSeparados() {
        personaConInscritos();
        when(bootcampGateway.consultarPeriodos(List.of(1L, 2L, 3L))).thenReturn(Flux.just(
                periodo(3L, "2027-03-01", 5), periodo(1L, "2027-01-01", 120), periodo(2L, "2027-01-10", 5)));

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(1L, 2L, 3L)))
                .expectError(ChoqueFechasException.class)
                .verify();
    }

    @Test
    void inscribir_deberiaFallar_cuandoSuperaElMaximoDeCincoBootcamps() {
        personaConInscritos(1L, 2L, 3L, 4L);

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(5L, 6L)))
                .expectError(LimiteInscripcionesException.class)
                .verify();

        verify(bootcampGateway, never()).consultarPeriodos(any());
    }

    @Test
    void inscribir_deberiaPermitirLlegarExactamenteACinco() {
        personaConInscritos(1L, 2L, 3L, 4L);
        when(bootcampGateway.consultarPeriodos(List.of(1L, 2L, 3L, 4L, 5L))).thenReturn(Flux.just(
                periodo(1L, "2027-01-01", 10), periodo(2L, "2027-02-01", 10), periodo(3L, "2027-03-01", 10),
                periodo(4L, "2027-04-01", 10), periodo(5L, "2027-05-01", 10)));
        when(inscripcionRepository.saveAll(any())).thenReturn(Mono.empty());

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(5L))).verifyComplete();
    }

    @Test
    void inscribir_deberiaFallar_cuandoYaEstaInscritoEnUnoDeLosBootcamps() {
        personaConInscritos(1L);

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(1L, 2L)))
                .expectError(YaInscritoException.class)
                .verify();

        verify(bootcampGateway, never()).consultarPeriodos(any());
    }

    @Test
    void inscribir_deberiaFallar_cuandoUnBootcampNoExiste() {
        personaConInscritos();
        when(bootcampGateway.consultarPeriodos(List.of(1L, 2L))).thenReturn(Flux.just(periodo(1L, "2027-01-01", 30)));

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(1L, 2L)))
                .expectError(BootcampNoExisteException.class)
                .verify();

        verify(inscripcionRepository, never()).saveAll(any());
    }

    @Test
    void inscribir_deberiaIgnorarUnBootcampYaInscritoQueFueEliminado() {
        personaConInscritos(9L);
        when(bootcampGateway.consultarPeriodos(List.of(9L, 2L))).thenReturn(Flux.just(periodo(2L, "2027-01-01", 30)));
        when(inscripcionRepository.saveAll(any())).thenReturn(Mono.empty());

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(2L))).verifyComplete();
    }

    @Test
    void inscribir_deberiaFallar_cuandoLaListaEstaVaciaORepetida() {
        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of()))
                .expectError(BootcampsRequeridosException.class).verify();
        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, null))
                .expectError(BootcampsRequeridosException.class).verify();
        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(1L, 1L)))
                .expectError(BootcampsRepetidosException.class).verify();

        verify(personaRepository, never()).findByCorreo(any());
    }

    @Test
    void inscribir_deberiaFallar_cuandoLaPersonaNoHaRegistradoSuPerfil() {
        when(personaRepository.findByCorreo(CORREO)).thenReturn(Mono.empty());

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(1L)))
                .expectError(PersonaNoExisteException.class)
                .verify();
    }

    @Test
    void inscribir_deberiaPropagarElError_cuandoBootcampServiceNoResponde() {
        personaConInscritos();
        when(bootcampGateway.consultarPeriodos(List.of(1L))).thenReturn(Flux.error(new BootcampServicioNoDisponibleException()));

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(1L)))
                .expectError(BootcampServicioNoDisponibleException.class)
                .verify();

        verify(inscripcionRepository, never()).saveAll(any());
    }

    @Test
    void consultar_deberiaDevolverLosBootcampsDeLaPersona() {
        personaConInscritos(1L, 4L);

        StepVerifier.create(inscripcionUseCase.consultar(CORREO))
                .assertNext(ids -> assertEquals(List.of(1L, 4L), ids))
                .verifyComplete();
    }

    @Test
    void consultar_deberiaFallar_cuandoLaPersonaNoExiste() {
        when(personaRepository.findByCorreo(CORREO)).thenReturn(Mono.empty());

        StepVerifier.create(inscripcionUseCase.consultar(CORREO))
                .expectError(PersonaNoExisteException.class)
                .verify();
    }
}
