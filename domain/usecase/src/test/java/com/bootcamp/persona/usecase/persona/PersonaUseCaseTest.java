package com.bootcamp.persona.usecase.persona;

import com.bootcamp.persona.model.exception.EdadInvalidaException;
import com.bootcamp.persona.model.exception.NombrePersonaObligatorioException;
import com.bootcamp.persona.model.exception.PersonaYaExisteException;
import com.bootcamp.persona.model.persona.Persona;
import com.bootcamp.persona.model.persona.gateways.PersonaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonaUseCaseTest {

    @Mock
    private PersonaRepository personaRepository;

    @InjectMocks
    private PersonaUseCase personaUseCase;

    private Persona persona(String nombre, Integer edad) {
        return Persona.builder().nombre(nombre).correo("ana@correo.com").edad(edad).build();
    }

    @Test
    void registrar_deberiaGuardarLaPersonaConElNombreSinEspacios() {
        when(personaRepository.findByCorreo("ana@correo.com")).thenReturn(Mono.empty());
        when(personaRepository.save(any(Persona.class))).thenAnswer(invocacion -> {
            Persona guardada = invocacion.getArgument(0);
            guardada.setId(1L);
            return Mono.just(guardada);
        });

        StepVerifier.create(personaUseCase.registrar(persona("  Ana  ", 25)))
                .assertNext(guardada -> {
                    assertEquals(1L, guardada.getId());
                    assertEquals("Ana", guardada.getNombre());
                    assertEquals("ana@correo.com", guardada.getCorreo());
                })
                .verifyComplete();
    }

    @Test
    void registrar_deberiaFallar_cuandoElNombreEstaVacio() {
        StepVerifier.create(personaUseCase.registrar(persona("   ", 25)))
                .expectError(NombrePersonaObligatorioException.class)
                .verify();
        StepVerifier.create(personaUseCase.registrar(persona(null, 25)))
                .expectError(NombrePersonaObligatorioException.class)
                .verify();

        verify(personaRepository, never()).save(any());
    }

    @Test
    void registrar_deberiaFallar_cuandoLaEdadNoEsValida() {
        StepVerifier.create(personaUseCase.registrar(persona("Ana", null)))
                .expectError(EdadInvalidaException.class)
                .verify();
        StepVerifier.create(personaUseCase.registrar(persona("Ana", 0)))
                .expectError(EdadInvalidaException.class)
                .verify();

        verify(personaRepository, never()).save(any());
    }

    @Test
    void registrar_deberiaFallar_cuandoElCorreoYaTienePersona() {
        when(personaRepository.findByCorreo("ana@correo.com")).thenReturn(Mono.just(persona("Ana", 25)));

        StepVerifier.create(personaUseCase.registrar(persona("Ana", 25)))
                .expectError(PersonaYaExisteException.class)
                .verify();

        verify(personaRepository, never()).save(any());
    }
}
