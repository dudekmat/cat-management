package com.github.dudekmat.catmanagement.user.adapter.`in`.web

import com.github.dudekmat.catmanagement.common.error.InvalidCredentialsException
import com.github.dudekmat.catmanagement.common.security.AppPrincipal
import com.github.dudekmat.catmanagement.user.application.domain.model.Identity
import com.github.dudekmat.catmanagement.user.application.domain.model.Permission
import com.github.dudekmat.catmanagement.user.application.domain.model.User
import com.github.dudekmat.catmanagement.user.application.port.`in`.GetUserUseCase
import com.github.dudekmat.catmanagement.user.application.port.`in`.LoginCommand
import com.github.dudekmat.catmanagement.user.application.port.`in`.LoginUseCase
import com.github.dudekmat.catmanagement.user.application.port.`in`.RegisterUserCommand
import com.github.dudekmat.catmanagement.user.application.port.`in`.RegisterUserUseCase
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.ObjectProvider
import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val registerUser: RegisterUserUseCase,
    private val loginUser: LoginUseCase,
    private val getUser: GetUserUseCase,
    private val sessionSignIn: SessionSignIn,
    private val clientRegistrations: ObjectProvider<ClientRegistrationRepository>,
) {
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(
        @RequestBody body: CredentialsRequest,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): UserResponse {
        val user = registerUser.register(RegisterUserCommand(body.username, body.password))
        sessionSignIn.signIn(user, request, response)
        return user.toResponse()
    }

    @PostMapping("/login")
    fun login(
        @RequestBody body: CredentialsRequest,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): UserResponse {
        val user = loginUser.login(LoginCommand(body.username, body.password)) ?: throw InvalidCredentialsException()
        sessionSignIn.signIn(user, request, response)
        return user.toResponse()
    }

    @GetMapping("/me")
    fun me(@AuthenticationPrincipal principal: AppPrincipal, authentication: Authentication): UserResponse {
        val granted = authentication.authorities.map { it.authority }
        return getUser.getUser(principal.userId).toResponse(Permission.entries.filter { it.name in granted }.toSet())
    }

    @GetMapping("/providers")
    fun providers() = ProvidersResponse(google = clientRegistrations.ifAvailable != null)

    @GetMapping("/csrf")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun issueCsrfCookie(token: CsrfToken) {
        token.token
    }
}

class CredentialsRequest(val username: String, val password: String)

data class ProvidersResponse(val google: Boolean)

data class UserResponse(
    val id: Long,
    val username: String?,
    val displayName: String,
    val permissions: Set<Permission>,
)

private fun User.toResponse(permissions: Set<Permission> = role.permissions) = UserResponse(
    id = id,
    username = (identity as? Identity.Password)?.username,
    displayName = displayName,
    permissions = permissions,
)
