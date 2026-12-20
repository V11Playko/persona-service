package com.bootcamp.persona.usecase.persona;

import com.bootcamp.persona.model.exception.EdadInvalidaException;
import com.bootcamp.persona.model.exception.NombrePersonaObligatorioException;
import com.bootcamp.persona.model.exception.PersonaYaExisteException;
import com.bootcamp.persona.model.persona.Persona;
import com.bootcamp.persona.model.persona.gateways.PersonaRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class PersonaUseCase {

    private final PersonaRepository personaRepository;

    // HU07: la persona completa su perfil (el correo sale de su token)
    public Mono<Persona> registrar(Persona persona) {
        return Mono.fromCallable(() -> validar(persona))
                .flatMap(valida -> personaRepository.findByCorreo(valida.getCorreo())
                        .flatMap(existente -> Mono.<Persona>error(new PersonaYaExisteException()))
                        .switchIfEmpty(Mono.defer(() -> personaRepository.save(valida))));
    }

    private Persona validar(Persona persona) {
        String nombre = persona.getNombre() == null ? "" : persona.getNombre().trim();
        if (nombre.isEmpty()) {
            throw new NombrePersonaObligatorioException();
        }
        if (persona.getEdad() == null || persona.getEdad() < 1) {
            throw new EdadInvalidaException();
        }
        persona.setNombre(nombre);
        return persona;
    }
}
