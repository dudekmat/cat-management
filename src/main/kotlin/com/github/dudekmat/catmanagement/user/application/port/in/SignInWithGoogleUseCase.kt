package com.github.dudekmat.catmanagement.user.application.port.`in`

import com.github.dudekmat.catmanagement.common.validation.validateSelf
import com.github.dudekmat.catmanagement.user.application.domain.model.User
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

interface SignInWithGoogleUseCase {
    fun signIn(command: SignInWithGoogleCommand): User
}

class SignInWithGoogleCommand(
    @field:NotBlank @field:Size(max = 255) val subject: String,
    displayName: String?,
) {
    val displayName: String = displayName?.replace("\u0000", "")?.trim()?.take(100)?.ifEmpty { null } ?: "Google user"

    init {
        validateSelf(this)
    }
}
