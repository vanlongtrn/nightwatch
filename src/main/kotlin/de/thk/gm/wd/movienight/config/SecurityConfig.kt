package de.thk.gm.wd.movienight.config

import de.thk.gm.wd.movienight.user.application.LoginSuccessHandler
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain

@EnableWebSecurity
@Configuration
class SecurityConfig(private val loginSuccessHandler: LoginSuccessHandler) {

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            csrf { disable() } //Schutz mit Token
            authorizeHttpRequests {
                // Nur eingeloggte Nutzer duerfen Filmabende anlegen/bearbeiten/löschen
                authorize("/movienights/add", hasAuthority("ROLE_USER"))
                authorize("/movienights/*/edit", hasAuthority("ROLE_USER"))

                // Nur eingeloggte Nutzer duerfen Filme als Abstimmungs-Kandidaten hinzufuegen
                authorize(HttpMethod.POST, "/movienights/*/movie-options", hasAuthority("ROLE_USER"))

                // Nur eingeloggte Nutzer duerfen abstimmen -> sichert den WebSocket-Handshake /vote ab
                authorize("/vote", hasAuthority("ROLE_USER"))

                // Nur eingeloggte Nutzer duerfen einen Film fuer Benachrichtigungen abonnieren
                authorize(HttpMethod.POST, "/movies/*/subscribe", hasAuthority("ROLE_USER"))

                // Nur eingeloggte Nutzer duerfen Teilnehmer hinzufügen/entfernen
                authorize("/movienights/*/participants/add", hasAuthority("ROLE_USER"))
                authorize(HttpMethod.POST, "/movienights/*/participants/*/remove", hasAuthority("ROLE_USER"))

                // Löschen eines Filmabends
                authorize(HttpMethod.POST, "/movienights/*", hasAuthority("ROLE_USER"))

                // Nur der Admin darf das Admin-Dashboard sehen
                authorize("/admin/**", hasAuthority("ROLE_ADMIN"))

                // Ajax-Aufrufe an die REST-API (PUT/PATCH/DELETE) nur fuer eingeloggte Nutzer.
                // Die Besitzpruefung passiert zusaetzlich im jeweiligen REST-Controller.
                authorize(HttpMethod.PUT, "/api/v1/**", hasAuthority("ROLE_USER"))
                authorize(HttpMethod.PATCH, "/api/v1/**", hasAuthority("ROLE_USER"))
                authorize(HttpMethod.DELETE, "/api/v1/**", hasAuthority("ROLE_USER"))

                // Startseite, Details ansehen, Filme, GET auf die REST-API ist frei
                authorize(anyRequest, permitAll)
            }
            formLogin { // /login
                permitAll()
                authenticationSuccessHandler = loginSuccessHandler
            }
            logout { // /logout
                permitAll()
            }
            httpBasic { }
        }
        return http.build()
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()
    }
}
