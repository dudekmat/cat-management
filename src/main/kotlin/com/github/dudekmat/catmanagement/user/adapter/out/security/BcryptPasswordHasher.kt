package com.github.dudekmat.catmanagement.user.adapter.out.security

import com.github.dudekmat.catmanagement.user.application.port.out.PasswordHasherPort
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component

@Component
class BcryptPasswordHasher(private val encoder: PasswordEncoder) : PasswordHasherPort {
    override fun hash(password: String) = checkNotNull(encoder.encode(password))

    override fun matches(password: String, hash: String) =
        encoder.matches(password, hash) && password.toByteArray().size <= MAX_BYTES_BCRYPT_COMPARES

    private companion object {
        const val MAX_BYTES_BCRYPT_COMPARES = 72
    }
}
