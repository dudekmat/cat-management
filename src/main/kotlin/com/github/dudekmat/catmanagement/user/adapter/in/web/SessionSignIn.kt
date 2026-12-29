package com.github.dudekmat.catmanagement.user.adapter.`in`.web

import com.github.dudekmat.catmanagement.user.application.domain.model.User
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.stereotype.Component

@Component
class SessionSignIn(
    private val sessionStrategy: SessionAuthenticationStrategy,
    private val contextRepository: SecurityContextRepository,
) {
    fun signIn(user: User, request: HttpServletRequest, response: HttpServletResponse) {
        val authentication = UsernamePasswordAuthenticationToken.authenticated(
            PasswordPrincipal(user.id), null, user.grantedAuthorities(),
        )
        sessionStrategy.onAuthentication(authentication, request, response)
        val context = SecurityContextHolder.createEmptyContext().apply { this.authentication = authentication }
        SecurityContextHolder.setContext(context)
        contextRepository.saveContext(context, request, response)
    }
}
