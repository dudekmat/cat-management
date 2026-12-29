package com.github.dudekmat.catmanagement.user.application.port.`in`

import com.github.dudekmat.catmanagement.common.validation.StorableText
import com.github.dudekmat.catmanagement.common.validation.validateSelf
import com.github.dudekmat.catmanagement.user.application.domain.model.User
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

interface LoginUseCase {
    fun login(command: LoginCommand): User?
}

class LoginCommand(username: String, @field:NotBlank @field:Size(max = 200) val password: String) {

    @field:NotBlank
    @field:Size(max = 200)
    @field:StorableText
    val username: String = normalizeUsername(username)

    init {
        validateSelf(this)
    }
}
