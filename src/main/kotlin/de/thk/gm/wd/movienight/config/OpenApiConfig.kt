package de.thk.gm.wd.movienight.config

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Swagger-/OpenAPI-Config. Aktiviert den "Authorize"-Button in der Swagger-UI,
 * ueber den ein JWT-Bearer-Token eingegeben werden kann. Dieser wird dann bei
 * allen Test-Requests automatisch als `Authorization: Bearer ...` mitgeschickt.
 */
@Configuration
class OpenApiConfig {

    @Bean
    fun openApi(): OpenAPI {
        val schemeName = "bearer-jwt"
        return OpenAPI()
            .info(Info().title("Watchparty API").version("v1"))
            .components(
                Components().addSecuritySchemes(
                    schemeName,
                    SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT"),
                )
            )
            .addSecurityItem(SecurityRequirement().addList(schemeName))
    }
}