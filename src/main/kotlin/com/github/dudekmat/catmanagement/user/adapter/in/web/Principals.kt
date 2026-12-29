package com.github.dudekmat.catmanagement.user.adapter.`in`.web

import com.github.dudekmat.catmanagement.common.security.AppPrincipal
import com.github.dudekmat.catmanagement.user.application.domain.model.User
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import java.io.Serializable

data class PasswordPrincipal(override val userId: Long) : AppPrincipal, Serializable

class GooglePrincipal(
    override val userId: Long,
    private val authorities: Collection<GrantedAuthority>,
    private val delegate: OidcUser,
) : AppPrincipal, OidcUser by delegate {
    override fun getAuthorities() = authorities
}

fun User.grantedAuthorities(): List<GrantedAuthority> = role.permissions.map { SimpleGrantedAuthority(it.name) }
