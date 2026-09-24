package de.thk.gm.wd.movienight.user.application

import de.thk.gm.wd.movienight.user.domain.Role
import de.thk.gm.wd.movienight.user.domain.User
import de.thk.gm.wd.movienight.user.domain.UserRepository
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
) : UserDetailsService {

    fun save(user: User): User {
        user.password = passwordEncoder.encode(user.password)!!
        return userRepository.save(user)
    }

    fun getByUsername(username: String): User? {
        return userRepository.findByUsername(username)
    }

    fun getAll(): List<User> {
        return userRepository.findAll().toList()
    }

    fun isAdmin(username: String): Boolean = getByUsername(username)?.role == Role.ADMIN

    fun deleteByUsername(username: String) {
        getByUsername(username)?.let { userRepository.delete(it) }
    }

    // Wird von Spring Security beim Login aufgerufen
    override fun loadUserByUsername(username: String): UserDetails {
        val user = getByUsername(username) ?: throw UsernameNotFoundException(username)
        return UserDetailsModel(user.username, user.password, user.role)
    }
}
