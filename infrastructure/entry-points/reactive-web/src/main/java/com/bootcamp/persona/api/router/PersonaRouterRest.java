package com.bootcamp.persona.api.router;

import com.bootcamp.persona.api.dto.request.InscripcionRequestDto;
import com.bootcamp.persona.api.dto.request.PersonaRequestDto;
import com.bootcamp.persona.api.dto.response.ErrorResponseDto;
import com.bootcamp.persona.api.dto.response.BootcampInscritosResponseDto;
import com.bootcamp.persona.api.dto.response.InscripcionesResponseDto;
import com.bootcamp.persona.api.handler.PersonaHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static com.bootcamp.persona.api.config.Constants.PERSONAS_BOOTCAMPS_PATH;
import static com.bootcamp.persona.api.config.Constants.INSCRIPCIONES_MAS_INSCRITO_PATH;
import static com.bootcamp.persona.api.config.Constants.PERSONAS_PATH;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class PersonaRouterRest {

    @RouterOperations({
            @RouterOperation(
                    path = PERSONAS_PATH,
                    method = RequestMethod.POST,
                    beanClass = PersonaHandler.class,
                    beanMethod = "registrarPersona",
                    operation = @Operation(
                            operationId = "registrarPersona",
                            summary = "Registrar el perfil de la persona que tiene el token (el correo sale del token)",
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = PersonaRequestDto.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Persona registrada"),
                                    @ApiResponse(responseCode = "400", description = "Datos invalidos",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
                                    @ApiResponse(responseCode = "409", description = "La persona ya esta registrada",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
                            })),
            @RouterOperation(
                    path = PERSONAS_BOOTCAMPS_PATH,
                    method = RequestMethod.POST,
                    beanClass = PersonaHandler.class,
                    beanMethod = "inscribirEnBootcamps",
                    operation = @Operation(
                            operationId = "inscribirEnBootcamps",
                            summary = "Inscribir a la persona del token en uno o varios bootcamps (maximo 5, sin choque de fechas)",
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = InscripcionRequestDto.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Inscripciones guardadas"),
                                    @ApiResponse(responseCode = "400", description = "Datos invalidos",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
                                    @ApiResponse(responseCode = "404", description = "La persona o un bootcamp no existe",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
                                    @ApiResponse(responseCode = "409", description = "Ya inscrito, limite superado o choque de fechas",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
                                    @ApiResponse(responseCode = "503", description = "Servicio de bootcamps no disponible",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
                            })),
            @RouterOperation(
                    path = PERSONAS_BOOTCAMPS_PATH,
                    method = RequestMethod.GET,
                    beanClass = PersonaHandler.class,
                    beanMethod = "consultarMisBootcamps",
                    operation = @Operation(
                            operationId = "consultarMisBootcamps",
                            summary = "Ids de los bootcamps en los que esta inscrita la persona del token",
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Bootcamps inscritos",
                                            content = @Content(schema = @Schema(implementation = InscripcionesResponseDto.class))),
                                    @ApiResponse(responseCode = "404", description = "La persona no esta registrada",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
                            })),
            @RouterOperation(
                    path = INSCRIPCIONES_MAS_INSCRITO_PATH,
                    method = RequestMethod.GET,
                    beanClass = PersonaHandler.class,
                    beanMethod = "consultarBootcampMasInscrito",
                    operation = @Operation(
                            operationId = "consultarBootcampMasInscrito",
                            summary = "Bootcamp con mas personas inscritas, con el nombre y correo de cada una (solo ADMIN)",
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Bootcamp con mas inscritos",
                                            content = @Content(schema = @Schema(implementation = BootcampInscritosResponseDto.class))),
                                    @ApiResponse(responseCode = "404", description = "No hay personas inscritas",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
                                    @ApiResponse(responseCode = "503", description = "Servicio de bootcamps no disponible",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
                            }))
    })
    @Bean
    public RouterFunction<ServerResponse> personaRouterFunction(PersonaHandler personaHandler) {
        return route(POST(PERSONAS_PATH), personaHandler::registrarPersona)
                .andRoute(POST(PERSONAS_BOOTCAMPS_PATH), personaHandler::inscribirEnBootcamps)
                .andRoute(GET(PERSONAS_BOOTCAMPS_PATH), personaHandler::consultarMisBootcamps)
                .andRoute(GET(INSCRIPCIONES_MAS_INSCRITO_PATH), personaHandler::consultarBootcampMasInscrito);
    }
}
