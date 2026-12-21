package com.bootcamp.persona.api.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"idBootcamp", "cantidadPersonas", "personas"})
public class BootcampInscritosResponseDto {
    private Long idBootcamp;
    private Integer cantidadPersonas;
    private List<PersonaInscritaResponseDto> personas;
}
