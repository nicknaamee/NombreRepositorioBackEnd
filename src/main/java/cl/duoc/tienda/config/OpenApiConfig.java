package cl.duoc.tienda.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracion de Swagger / OpenAPI 3 (IE3.2.1).
 * Agrega el boton "Authorize" en Swagger UI para enviar "Authorization: Bearer <token>"
 * al probar endpoints protegidos.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API Tienda Subdireccion del Kizazo",
                version = "v1 / v2",
                description = "Backend REST en Spring Boot para la asignatura Desarrollo Fullstack II."
        ),
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Ingresa el token JWT obtenido desde /v1/auth/login (sin escribir la palabra Bearer)."
)
public class OpenApiConfig {
}
