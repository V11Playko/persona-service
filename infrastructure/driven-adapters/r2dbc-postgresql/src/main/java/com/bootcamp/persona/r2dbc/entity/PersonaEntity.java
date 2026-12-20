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
@Table("personas")
public class PersonaEntity {
    @Id
    private Long id;
    private String nombre;
    private String correo;
    private Integer edad;
}
