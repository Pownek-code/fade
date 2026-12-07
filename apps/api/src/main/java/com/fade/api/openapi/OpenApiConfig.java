package com.fade.api.openapi;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

/**
 * The top of the contract: title, version, and the server URL.
 *
 * <p>springdoc builds the rest by reading the controllers (paths, methods), the records
 * (schemas) and the annotations ({@code @Operation}, {@code @ApiResponse}, {@code @Schema}).
 */
@Configuration
class OpenApiConfig {

    @Bean
    OpenAPI fadeOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Fade API")
                        .version("v1")
                        .description("Backend of Fade. Every path is under /api."))
                // A relative server URL: the same contract works locally and behind nginx, and
                // the generated file doesn't change with the host it was exported on.
                .servers(List.of(new Server().url("/")));
    }
}
