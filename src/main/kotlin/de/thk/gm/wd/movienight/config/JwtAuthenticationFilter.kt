package de.thk.gm.wd.movienight.config

import io.jsonwebtoken.JwtException
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(private val jwtService: JwtService) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val header = request.getHeader("Authorization")
        if (header != null && header.startsWith("Bearer ") && SecurityContextHolder.getContext().authentication == null) {
            val token = header.removePrefix("Bearer ").trim()
            try {
                val claims = jwtService.parseClaims(token)
                val username = claims.subject
                val role = claims.get("role", String::class.java)
                val auth = UsernamePasswordAuthenticationToken(
                    username,
                    null,
                    listOf(SimpleGrantedAuthority("ROLE_$role")),
                )
                SecurityContextHolder.getContext().authentication = auth
            } catch (_: JwtException) {
                // Ungueltiges Token: einfach kein Auth setzen, Endpoint entscheidet dann via Rolle.
            }
        }
        filterChain.doFilter(request, response)
    }
}
