package com.bootcamp.persona.api.handler;

import com.bootcamp.persona.api.dto.request.InscripcionRequestDto;
import com.bootcamp.persona.api.dto.request.PersonaRequestDto;
import com.bootcamp.persona.api.dto.response.InscripcionesResponseDto;
import com.bootcamp.persona.api.mapper.IInscritosResponseMapper;
import com.bootcamp.persona.api.mapper.IPersonaRequestMapper;
import com.bootcamp.persona.usecase.inscripcion.InscripcionUseCase;
import com.bootcamp.persona.usecase.persona.PersonaUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static com.bootcamp.persona.api.config.Constants.CLAIM_EMAIL;

@Component
@RequiredArgsConstructor
public class PersonaHandler {

    private final PersonaUseCase personaUseCase;
    private final InscripcionUseCase inscripcionUseCase;
    private final IPersonaRequestMapper personaRequestMapper;
    private final IInscritosResponseMapper inscritosResponseMapper;

    public Mono<ServerResponse> registrarPersona(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(PersonaRequestDto.class)
                .flatMap(request -> correoDelToken().map(correo -> {
                    var persona = personaRequestMapper.toPersona(request);
                    persona.setCorreo(correo);
                    return persona;
                }))
                .flatMap(personaUseCase::registrar)
                .then(ServerResponse.status(201).build());
    }

    public Mono<ServerResponse> inscribirEnBootcamps(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(InscripcionRequestDto.class)
                .flatMap(request -> correoDelToken()
                        .flatMap(correo -> inscripcionUseCase.inscribir(correo, request.getIdsBootcamp())))
                .then(ServerResponse.status(201).build());
    }

    public Mono<ServerResponse> consultarMisBootcamps(ServerRequest serverRequest) {
        return correoDelToken()
                .flatMap(inscripcionUseCase::consultar)
                .map(InscripcionesResponseDto::new)
                .flatMap(respuesta -> ServerResponse.ok().bodyValue(respuesta));
    }

    // HU09: solo ADMIN
    public Mono<ServerResponse> consultarBootcampMasInscrito(ServerRequest serverRequest) {
        return inscripcionUseCase.consultarMasInscrito()
                .map(inscritosResponseMapper::toResponse)
                .flatMap(respuesta -> ServerResponse.ok().bodyValue(respuesta));
    }

    // La persona se identifica por el correo de su token, nunca por un dato que mande en el body
    private Mono<String> correoDelToken() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .filter(JwtAuthenticationToken.class::isInstance)
                .map(autenticacion -> ((JwtAuthenticationToken) autenticacion).getToken().getClaimAsString(CLAIM_EMAIL));
    }
}
