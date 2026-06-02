package rw.gov.erp.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Rwanda Government ERP - Employee & Payroll Management API",
        version = "1.0.0",
        description = "Enterprise Resource Planning System for the Government of Rwanda. " +
                      "Provides endpoints for Employee Management, User Management, " +
                      "Deduction Management, and Payroll Processing.",
        contact = @Contact(name = "Rwanda Government ICT", email = "ict@gov.rw")
    ),
    servers = @Server(url = "http://localhost:8080", description = "Development Server"),
    security = @SecurityRequirement(name = "Bearer Authentication")
)
@SecurityScheme(
    name = "Bearer Authentication",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    scheme = "bearer",
    in = SecuritySchemeIn.HEADER,
    description = "Provide a valid JWT token. Example: Bearer eyJhbGci..."
)
public class OpenApiConfig {
}
