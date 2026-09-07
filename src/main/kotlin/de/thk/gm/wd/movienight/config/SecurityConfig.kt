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
                authorize("/swagger-ui.html", permitAll)
                authorize("/v3/api-docs/**", permitAll)

                // STOMP-Handshake laeuft ueber HTTP-Upgrade, Auth via JWT im CONNECT-Frame
                authorize("/ws/**", permitAll)

                // Alle REST-Endpoints (auch GETs) brauchen ein gueltiges JWT.
                // Ausnahmen: /api/v1/auth/** (siehe oben) und /api/v1/activity (Feed ist oeffentlich lesbar).
                authorize(HttpMethod.GET, "/api/v1/activity", permitAll)
                authorize("/api/v1/**", hasAuthority("ROLE_USER"))

                // Admin-Bereich
                authorize("/admin/**", hasAuthority("ROLE_ADMIN"))

                // Alles andere (Landing-Page, FreeMarker-Reste) bleibt offen,
                // bis der React-Umbau abgeschlossen ist.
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
