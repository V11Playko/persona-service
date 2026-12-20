package com.bootcamp.persona.r2dbc.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table("bootcamp_persona")
public class InscripcionEntity {
    @Id
    private Long id;
    private Long idPersona;
    private Long idBootcamp;
}
