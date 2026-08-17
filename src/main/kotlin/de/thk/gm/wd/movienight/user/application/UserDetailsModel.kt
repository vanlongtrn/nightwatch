package de.thk.gm.wd.movienight.user.application

import de.thk.gm.wd.movienight.user.domain.Role
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

class UserDetailsModel(
    private val username: String,
    private val password: String,
    private val role: Role,
) : UserDetails {
    private val prefix: String = "ROLE_"

    override fun getAuthorities(): MutableCollection<out GrantedAuthority> {
        val list: MutableList<GrantedAuthority> = mutableListOf()
        list.add(SimpleGrantedAuthority(prefix + this.role))
        return list
    }

    override fun getPassword(): String {
        return this.password
    }

    override fun getUsername(): String {
        return this.username
    }
}
