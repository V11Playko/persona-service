package com.bootcamp.persona.api.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"nombre", "correo"})
public class PersonaInscritaResponseDto {
    private String nombre;
    private String correo;
}
