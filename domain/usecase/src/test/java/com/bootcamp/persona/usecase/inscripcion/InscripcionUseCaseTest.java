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
import com.bootcamp.persona.model.exception.SinInscripcionesException;
import com.bootcamp.persona.model.inscripcion.ConteoBootcamp;
import com.bootcamp.persona.model.inscripcion.Inscripcion;
import com.bootcamp.persona.model.inscripcion.gateways.InscripcionRepository;
import com.bootcamp.persona.model.persona.Persona;
import com.bootcamp.persona.model.persona.gateways.PersonaRepository;
import com.bootcamp.persona.model.reporte.gateways.ReporteGateway;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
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

    @Mock
    private ReporteGateway reporteGateway;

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
    void inscribir_deberiaInformarAlReporteElTotalDeCadaBootcamp() {
        personaConInscritos();
        when(bootcampGateway.consultarPeriodos(List.of(1L, 2L))).thenReturn(Flux.just(
                periodo(1L, "2027-01-01", 30), periodo(2L, "2027-03-01", 30)));
        when(inscripcionRepository.saveAll(any())).thenReturn(Mono.empty());
        when(inscripcionRepository.countByIdBootcamp(1L)).thenReturn(Mono.just(4L));
        when(inscripcionRepository.countByIdBootcamp(2L)).thenReturn(Mono.just(1L));
        when(reporteGateway.actualizarPersonas(any(), anyInt())).thenReturn(Mono.empty());

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(1L, 2L))).verifyComplete();

        verify(reporteGateway, timeout(2000)).actualizarPersonas(1L, 4);
        verify(reporteGateway, timeout(2000)).actualizarPersonas(2L, 1);
    }

    @Test
    void inscribir_deberiaResponder_aunqueElReporteFalle() {
        personaConInscritos();
        when(bootcampGateway.consultarPeriodos(List.of(1L))).thenReturn(Flux.just(periodo(1L, "2027-01-01", 30)));
        when(inscripcionRepository.saveAll(any())).thenReturn(Mono.empty());
        when(inscripcionRepository.countByIdBootcamp(1L)).thenReturn(Mono.just(1L));
        when(reporteGateway.actualizarPersonas(1L, 1)).thenReturn(Mono.error(new IllegalStateException("reporte caido")));

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(1L))).verifyComplete();

        verify(reporteGateway, timeout(2000)).actualizarPersonas(1L, 1);
    }

    @Test
    void inscribir_deberiaResponder_aunqueElReporteNuncaTermine() {
        personaConInscritos();
        when(bootcampGateway.consultarPeriodos(List.of(1L))).thenReturn(Flux.just(periodo(1L, "2027-01-01", 30)));
        when(inscripcionRepository.saveAll(any())).thenReturn(Mono.empty());
        when(inscripcionRepository.countByIdBootcamp(1L)).thenReturn(Mono.just(1L));
        when(reporteGateway.actualizarPersonas(1L, 1)).thenReturn(Mono.never());

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(1L)))
                .expectComplete()
                .verify(java.time.Duration.ofSeconds(2));

        verify(reporteGateway, timeout(2000)).actualizarPersonas(1L, 1);
    }

    @Test
    void inscribir_noDeberiaInformarAlReporte_cuandoHayChoque() {
        personaConInscritos();
        when(bootcampGateway.consultarPeriodos(List.of(1L, 2L))).thenReturn(Flux.just(
                periodo(1L, "2027-01-01", 30), periodo(2L, "2027-01-30", 30)));

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(1L, 2L)))
                .expectError(ChoqueFechasException.class)
                .verify();

        verify(reporteGateway, never()).actualizarPersonas(any(), anyInt());
    }

    @Test
    void consultarMasInscrito_deberiaRetornarElBootcampConMasPersonasYSusPersonas() {
        when(inscripcionRepository.contarPorBootcamp()).thenReturn(Flux.just(
                new ConteoBootcamp(2L, 2L), new ConteoBootcamp(1L, 1L)));
        when(bootcampGateway.consultarPeriodos(List.of(2L, 1L))).thenReturn(Flux.just(
                periodo(1L, "2027-01-01", 30), periodo(2L, "2027-03-01", 30)));
        when(inscripcionRepository.findIdsPersonaByBootcamp(2L)).thenReturn(Flux.just(7L, 8L));
        when(personaRepository.findAllByIds(List.of(7L, 8L))).thenReturn(Flux.just(
                persona(), Persona.builder().id(8L).nombre("Luis").correo("luis@correo.com").edad(30).build()));

        StepVerifier.create(inscripcionUseCase.consultarMasInscrito())
                .assertNext(resultado -> {
                    assertEquals(2L, resultado.getIdBootcamp());
                    assertEquals(List.of("ana@correo.com", "luis@correo.com"),
                            resultado.getPersonas().stream().map(Persona::getCorreo).toList());
                })
                .verifyComplete();
    }

    @Test
    void consultarMasInscrito_deberiaSaltarElBootcampEliminado() {
        when(inscripcionRepository.contarPorBootcamp()).thenReturn(Flux.just(
                new ConteoBootcamp(5L, 9L), new ConteoBootcamp(2L, 3L)));
        // el bootcamp 5 ya no existe en bootcamp-service
        when(bootcampGateway.consultarPeriodos(List.of(5L, 2L))).thenReturn(Flux.just(periodo(2L, "2027-03-01", 30)));
        when(inscripcionRepository.findIdsPersonaByBootcamp(2L)).thenReturn(Flux.just(7L));
        when(personaRepository.findAllByIds(List.of(7L))).thenReturn(Flux.just(persona()));

        StepVerifier.create(inscripcionUseCase.consultarMasInscrito())
                .assertNext(resultado -> assertEquals(2L, resultado.getIdBootcamp()))
                .verifyComplete();
    }

    @Test
    void consultarMasInscrito_deberiaFallar_cuandoNoHayInscripciones() {
        when(inscripcionRepository.contarPorBootcamp()).thenReturn(Flux.empty());

        StepVerifier.create(inscripcionUseCase.consultarMasInscrito())
                .expectError(SinInscripcionesException.class)
                .verify();

        verify(bootcampGateway, never()).consultarPeriodos(any());
    }

    @Test
    void consultarMasInscrito_deberiaFallar_cuandoTodosLosBootcampsInscritosFueronEliminados() {
        when(inscripcionRepository.contarPorBootcamp()).thenReturn(Flux.just(new ConteoBootcamp(5L, 2L)));
        when(bootcampGateway.consultarPeriodos(List.of(5L))).thenReturn(Flux.empty());

        StepVerifier.create(inscripcionUseCase.consultarMasInscrito())
                .expectError(SinInscripcionesException.class)
                .verify();
    }

    @Test
    void consultarMasInscrito_deberiaFallar_cuandoBootcampServiceNoResponde() {
        when(inscripcionRepository.contarPorBootcamp()).thenReturn(Flux.just(new ConteoBootcamp(5L, 2L)));
        when(bootcampGateway.consultarPeriodos(any())).thenReturn(Flux.error(new BootcampServicioNoDisponibleException()));

        StepVerifier.create(inscripcionUseCase.consultarMasInscrito())
                .expectError(BootcampServicioNoDisponibleException.class)
                .verify();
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
        when(bootcampGateway.consultarPeriodos(List.of(1L, 2L, 3L, 4L, 5L, 6L))).thenReturn(Flux.just(
                periodo(1L, "2027-01-01", 10), periodo(2L, "2027-02-01", 10), periodo(3L, "2027-03-01", 10),
                periodo(4L, "2027-04-01", 10), periodo(5L, "2027-05-01", 10), periodo(6L, "2027-06-01", 10)));

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(5L, 6L)))
                .expectError(LimiteInscripcionesException.class)
                .verify();

        verify(inscripcionRepository, never()).saveAll(any());
    }

    @Test
    void inscribir_noDeberiaContarLosBootcampsEliminadosParaElMaximo() {
        personaConInscritos(1L, 2L, 3L, 4L, 5L);
        when(bootcampGateway.consultarPeriodos(List.of(1L, 2L, 3L, 4L, 5L, 6L))).thenReturn(Flux.just(
                periodo(1L, "2027-01-01", 10), periodo(2L, "2027-02-01", 10), periodo(3L, "2027-03-01", 10),
                periodo(4L, "2027-04-01", 10), periodo(6L, "2027-06-01", 10)));
        when(inscripcionRepository.saveAll(any())).thenReturn(Mono.empty());

        StepVerifier.create(inscripcionUseCase.inscribir(CORREO, List.of(6L))).verifyComplete();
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
