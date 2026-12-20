package com.bootcamp.persona.api.documentation;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("Persona Service")
                .description("Microservicio que administra las personas y sus inscripciones a bootcamps")
                .version("1.0.0"));
    }
}
