package com.financedashboard.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI financeDashboardOpenApi() {
        final String schemeName = "bearerAuth";
        return new OpenAPI()
                .info(
                        new Info()
                                .title("Finance Dashboard API")
                                .version("1.0.0")
                                .description(
                                        "REST API for finance records, users, and dashboards.\n\n"
                                                + "**Security:** When `app.security.jwt.enabled=true`, use `POST /api/v1/auth/login` "
                                                + "and send `Authorization: Bearer <token>` on other routes. "
                                                + "When JWT is disabled, use HTTP Basic with email and password.\n\n"
                                                + "**Records:** `DELETE /api/v1/records/{id}` performs a **soft delete** "
                                                + "(rows are hidden, not removed). Responses include audit timestamps and optional `createdBy`.\n\n"
                                                + "**Roles:** VIEWER (read + recent activity), ANALYST (+ dashboard analytics), "
                                                + "ADMIN (full CRUD and user management).")
                                .contact(new Contact().name("Finance Dashboard Backend")))
                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        schemeName,
                                        new SecurityScheme()
                                                .name(schemeName)
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")));
    }
}
