package com.bootcamp.persona.model.inscripcion;

import com.bootcamp.persona.model.persona.Persona;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class BootcampInscritos {
    private final Long idBootcamp;
    private final List<Persona> personas;
}
