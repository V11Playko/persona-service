package com.bootcamp.persona.api.exceptionhandler;

import com.bootcamp.persona.api.dto.response.ErrorResponseDto;
import com.bootcamp.persona.model.exception.BootcampNoExisteException;
import com.bootcamp.persona.model.exception.BootcampServicioNoDisponibleException;
import com.bootcamp.persona.model.exception.BootcampsRepetidosException;
import com.bootcamp.persona.model.exception.BootcampsRequeridosException;
import com.bootcamp.persona.model.exception.ChoqueFechasException;
import com.bootcamp.persona.model.exception.EdadInvalidaException;
import com.bootcamp.persona.model.exception.LimiteInscripcionesException;
import com.bootcamp.persona.model.exception.NombrePersonaObligatorioException;
import com.bootcamp.persona.model.exception.PersonaNoExisteException;
import com.bootcamp.persona.model.exception.PersonaYaExisteException;
import com.bootcamp.persona.model.exception.SinInscripcionesException;
import com.bootcamp.persona.model.exception.YaInscritoException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.HttpMessageWriter;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.HandlerStrategies;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.reactive.result.view.ViewResolver;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.util.List;

import static com.bootcamp.persona.api.config.Constants.BOOTCAMPS_REPETIDOS_MESSAGE;
import static com.bootcamp.persona.api.config.Constants.BOOTCAMPS_REQUERIDOS_MESSAGE;
import static com.bootcamp.persona.api.config.Constants.BOOTCAMP_NO_EXISTE_MESSAGE;
import static com.bootcamp.persona.api.config.Constants.BOOTCAMP_SERVICIO_NO_DISPONIBLE_MESSAGE;
import static com.bootcamp.persona.api.config.Constants.CHOQUE_FECHAS_MESSAGE;
import static com.bootcamp.persona.api.config.Constants.EDAD_INVALIDA_MESSAGE;
import static com.bootcamp.persona.api.config.Constants.ERROR_INTERNO_MESSAGE;
import static com.bootcamp.persona.api.config.Constants.LIMITE_INSCRIPCIONES_MESSAGE;
import static com.bootcamp.persona.api.config.Constants.NOMBRE_OBLIGATORIO_MESSAGE;
import static com.bootcamp.persona.api.config.Constants.PERSONA_NO_EXISTE_MESSAGE;
import static com.bootcamp.persona.api.config.Constants.PERSONA_YA_EXISTE_MESSAGE;
import static com.bootcamp.persona.api.config.Constants.PETICION_INVALIDA_MESSAGE;
import static com.bootcamp.persona.api.config.Constants.SIN_INSCRIPCIONES_MESSAGE;
import static com.bootcamp.persona.api.config.Constants.YA_INSCRITO_MESSAGE;

@Slf4j
@Component
@Order(-2)
public class GlobalExceptionHandler implements WebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable error) {
        ErrorResponseDto body = construir(exchange, error);
        return ServerResponse.status(body.getStatus())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .flatMap(response -> response.writeTo(exchange, new ServerResponse.Context() {
                    @Override
                    public List<HttpMessageWriter<?>> messageWriters() {
                        return HandlerStrategies.withDefaults().messageWriters();
                    }

                    @Override
                    public List<ViewResolver> viewResolvers() {
                        return List.of();
                    }
                }));
    }

    private ErrorResponseDto construir(ServerWebExchange exchange, Throwable error) {
        return switch (error) {
            case NombrePersonaObligatorioException e -> respuesta(HttpStatus.BAD_REQUEST, NOMBRE_OBLIGATORIO_MESSAGE);
            case EdadInvalidaException e -> respuesta(HttpStatus.BAD_REQUEST, EDAD_INVALIDA_MESSAGE);
            case BootcampsRequeridosException e -> respuesta(HttpStatus.BAD_REQUEST, BOOTCAMPS_REQUERIDOS_MESSAGE);
            case BootcampsRepetidosException e -> respuesta(HttpStatus.BAD_REQUEST, BOOTCAMPS_REPETIDOS_MESSAGE);
            case PersonaNoExisteException e -> respuesta(HttpStatus.NOT_FOUND, PERSONA_NO_EXISTE_MESSAGE);
            case BootcampNoExisteException e -> respuesta(HttpStatus.NOT_FOUND, BOOTCAMP_NO_EXISTE_MESSAGE);
            case SinInscripcionesException e -> respuesta(HttpStatus.NOT_FOUND, SIN_INSCRIPCIONES_MESSAGE);
            case PersonaYaExisteException e -> respuesta(HttpStatus.CONFLICT, PERSONA_YA_EXISTE_MESSAGE);
            case YaInscritoException e -> respuesta(HttpStatus.CONFLICT, YA_INSCRITO_MESSAGE);
            case LimiteInscripcionesException e -> respuesta(HttpStatus.CONFLICT, LIMITE_INSCRIPCIONES_MESSAGE);
            case ChoqueFechasException e -> respuesta(HttpStatus.CONFLICT, CHOQUE_FECHAS_MESSAGE);
            case BootcampServicioNoDisponibleException e ->
                    respuesta(HttpStatus.SERVICE_UNAVAILABLE, BOOTCAMP_SERVICIO_NO_DISPONIBLE_MESSAGE);
            case ResponseStatusException e when e.getStatusCode().is4xxClientError() ->
                    respuesta(HttpStatus.valueOf(e.getStatusCode().value()), PETICION_INVALIDA_MESSAGE);
            default -> {
                log.error("Error no controlado en {} {}", exchange.getRequest().getMethod(),
                        exchange.getRequest().getURI().getPath(), error);
                yield respuesta(HttpStatus.INTERNAL_SERVER_ERROR, ERROR_INTERNO_MESSAGE + ": " + detalle(error));
            }
        };
    }

    private String detalle(Throwable error) {
        return error.getClass().getSimpleName() + " - " + error.getMessage();
    }

    private ErrorResponseDto respuesta(HttpStatus status, String message) {
        return new ErrorResponseDto(status.value(), message);
    }
}
