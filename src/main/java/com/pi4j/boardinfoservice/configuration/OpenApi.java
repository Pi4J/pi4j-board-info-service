package com.pi4j.boardinfoservice.configuration;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * https://springdoc.org/v2/#migrating-from-springfox
 */
@Configuration
public class OpenApi {
    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("pi4j")
                .pathsToMatch("/api/**")
                .build();
    }

    @Bean
    public OpenAPI springOpenApi() {
        return new OpenAPI()
                // Relative URL, so Swagger UI calls the API with the same scheme and host as the page.
                // A generated URL is http:// behind the HTTPS proxy, which browsers block as mixed content.
                .servers(List.of(new Server().url("/")))
                .info(new Info().title("Pi4J API")
                        .description("Information about Raspberry Pi")
                        .version("v0.0.1")
                        .license(new License().name("Apache 2.0").url("http://springdoc.org")))
                .externalDocs(new ExternalDocumentation()
                        .description("Pi4J Documentation")
                        .url("https://pi4j.com/"));
    }
}
