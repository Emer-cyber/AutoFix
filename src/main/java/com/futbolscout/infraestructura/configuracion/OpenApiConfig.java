package com.futbolscout.infraestructura.configuracion;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("AutoFix Pro API - Sistema de Gestión de Taller Mecánico & Órdenes de Trabajo")
                        .version("2.0.0")
                        .description("API REST en Spring Boot 3 con Arquitectura Hexagonal para la administración de clientes, vehículos, mecánicos especializados, almacén de repuestos y ciclo de vida de Órdenes de Trabajo (OT).")
                        .contact(new Contact().name("AutoFix Pro Team - Tecsup Arequipa").email("soporte@autofixpro.com"))
                        .license(new License().name("Apache 2.0").url("https://springdoc.org")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Ingrese su token JWT generado en /api/v1/autenticacion/login")));
    }
}
