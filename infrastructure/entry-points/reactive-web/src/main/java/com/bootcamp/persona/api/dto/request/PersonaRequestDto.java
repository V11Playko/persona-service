package com.bootcamp.persona.api.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonaRequestDto {
    private String nombre;
    private Integer edad;
}
