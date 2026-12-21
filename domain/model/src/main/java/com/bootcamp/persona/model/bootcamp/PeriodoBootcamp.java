package com.bootcamp.persona.model.bootcamp;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class PeriodoBootcamp {
    private final Long idBootcamp;
    private final LocalDate inicio;
    private final Integer duracion;

    // Primer dia libre despues del bootcamp (el dia de fin no cuenta como ocupado)
    public LocalDate fin() {
        return inicio.plusDays(duracion);
    }
}
