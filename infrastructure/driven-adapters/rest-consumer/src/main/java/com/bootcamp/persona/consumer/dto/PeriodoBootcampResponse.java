package com.bootcamp.persona.consumer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PeriodoBootcampResponse {
    private Long id;
    private String fechaLanzamiento;
    private Integer duracion;
}
