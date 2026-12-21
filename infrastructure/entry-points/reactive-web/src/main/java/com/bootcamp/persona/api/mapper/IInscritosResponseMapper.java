package com.bootcamp.persona.api.mapper;

import com.bootcamp.persona.api.dto.response.BootcampInscritosResponseDto;
import com.bootcamp.persona.model.inscripcion.BootcampInscritos;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IInscritosResponseMapper {

    @Mapping(target = "cantidadPersonas", expression = "java(inscritos.getPersonas().size())")
    BootcampInscritosResponseDto toResponse(BootcampInscritos inscritos);
}
