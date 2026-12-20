package com.bootcamp.persona.api.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InscripcionRequestDto {
    private List<Long> idsBootcamp;
}
