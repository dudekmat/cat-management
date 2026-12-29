package com.github.dudekmat.catmanagement.user.adapter.`in`.startup

import com.github.dudekmat.catmanagement.user.application.port.`in`.BootstrapAdminUseCase
import com.github.dudekmat.catmanagement.user.application.port.`in`.RegisterUserCommand
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component

@Component
class AdminBootstrap(
    private val bootstrapAdmin: BootstrapAdminUseCase,
    @Value("\${app.admin.username:}") private val username: String,
    @Value("\${app.admin.password:}") private val password: String,
) : ApplicationRunner {

    override fun run(args: ApplicationArguments) {
        if (username.isBlank() && password.isBlank()) return
        check(username.isNotBlank() && password.isNotBlank()) {
            "Set both APP_ADMIN_USERNAME and APP_ADMIN_PASSWORD, or neither"
        }
        bootstrapAdmin.bootstrapAdmin(RegisterUserCommand(username, password))
    }
}
