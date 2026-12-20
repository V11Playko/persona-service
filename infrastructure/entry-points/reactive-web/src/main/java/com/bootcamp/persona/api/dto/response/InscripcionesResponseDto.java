package com.bootcamp.persona.api.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"idsBootcamp"})
public class InscripcionesResponseDto {
    private List<Long> idsBootcamp;
}
