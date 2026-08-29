package de.thk.gm.wd.movienight.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@EnableWebSecurity
@Configuration
class SecurityConfig(private val jwtFilter: JwtAuthenticationFilter) {

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            csrf { disable() }
            // Stateless: keine Sessions, jeder Request bringt sein eigenes JWT mit.
            sessionManagement {
                sessionCreationPolicy = SessionCreationPolicy.STATELESS
            }
            authorizeHttpRequests {
                // Auth-Endpoints (Register/Login) sind frei
                authorize("/api/v1/auth/**", permitAll)

                // Actuator / Swagger sind lesbar
                authorize("/actuator/**", permitAll)
                authorize("/swagger-ui/**", permitAll)
                authorize("/v3/api-docs/**", permitAll)

                // Schreibzugriffe auf die REST-API brauchen ein gueltiges JWT
                authorize(HttpMethod.POST, "/api/v1/**", hasAuthority("ROLE_USER"))
                authorize(HttpMethod.PUT, "/api/v1/**", hasAuthority("ROLE_USER"))
                authorize(HttpMethod.PATCH, "/api/v1/**", hasAuthority("ROLE_USER"))
                authorize(HttpMethod.DELETE, "/api/v1/**", hasAuthority("ROLE_USER"))

                // Admin-Bereich
                authorize("/admin/**", hasAuthority("ROLE_ADMIN"))

                // GET auf REST-API und die noch vorhandenen FreeMarker-Seiten
                // (bis der React-Umbau abgeschlossen ist) sind frei zugaenglich.
                authorize(anyRequest, permitAll)
            }
            addFilterBefore<UsernamePasswordAuthenticationFilter>(jwtFilter)
        }
        return http.build()
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()
    }
}
