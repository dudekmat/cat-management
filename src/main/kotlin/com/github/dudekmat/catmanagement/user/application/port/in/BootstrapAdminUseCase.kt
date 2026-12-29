package com.github.dudekmat.catmanagement.user.application.port.`in`

interface BootstrapAdminUseCase {
    fun bootstrapAdmin(credentials: RegisterUserCommand)
}
