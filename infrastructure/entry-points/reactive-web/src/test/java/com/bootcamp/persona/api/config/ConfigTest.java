package com.bootcamp.persona.api.config;

import com.bootcamp.persona.api.handler.PersonaHandler;
import com.bootcamp.persona.api.mapper.IInscritosResponseMapper;
import com.bootcamp.persona.api.mapper.IPersonaRequestMapper;
import com.bootcamp.persona.api.router.PersonaRouterRest;
import com.bootcamp.persona.usecase.inscripcion.InscripcionUseCase;
import com.bootcamp.persona.usecase.persona.PersonaUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

@ContextConfiguration(classes = {PersonaRouterRest.class, PersonaHandler.class})
@WebFluxTest
@Import({CorsConfig.class, SecurityHeadersConfig.class, SecurityConfig.class, SecurityErrorHandlers.class})
@TestPropertySource(properties = "jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=")
class ConfigTest {

    @MockitoBean
    private PersonaUseCase personaUseCase;

    @MockitoBean
    private InscripcionUseCase inscripcionUseCase;

    @MockitoBean
    private IPersonaRequestMapper personaRequestMapper;

    @MockitoBean
    private IInscritosResponseMapper inscritosResponseMapper;

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void corsConfigurationShouldAllowOrigins() {
        webTestClient.get()
                .uri("/api/no-existe")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectHeader().valueEquals("Content-Security-Policy",
                        "default-src 'self'; frame-ancestors 'self'; form-action 'self'")
                .expectHeader().valueEquals("Strict-Transport-Security", "max-age=31536000; includeSubDomains; preload")
                .expectHeader().valueEquals("X-Content-Type-Options", "nosniff")
                .expectHeader().doesNotExist("Server")
                .expectHeader().valueEquals("Cache-Control", "no-store")
                .expectHeader().valueEquals("Pragma", "no-cache")
                .expectHeader().valueEquals("Referrer-Policy", "strict-origin-when-cross-origin");
    }

}
