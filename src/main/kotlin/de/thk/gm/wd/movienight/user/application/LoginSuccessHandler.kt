package de.thk.gm.wd.movienight.user.application

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.Authentication
import org.springframework.security.core.authority.AuthorityUtils
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.stereotype.Component

// Entscheidet nach dem Login, wohin weitergeleitet wird
@Component
class LoginSuccessHandler : AuthenticationSuccessHandler {
    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication,
    ) {
        val roles = AuthorityUtils.authorityListToSet(authentication.authorities)
        if (roles.contains("ROLE_ADMIN")) {
            response.sendRedirect("/admin/dashboard")
        } else {
            response.sendRedirect("/")
        }
    }
}
