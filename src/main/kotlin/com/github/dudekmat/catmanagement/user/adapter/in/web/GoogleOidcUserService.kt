package com.github.dudekmat.catmanagement.user.adapter.`in`.web

import com.github.dudekmat.catmanagement.user.application.port.`in`.SignInWithGoogleCommand
import com.github.dudekmat.catmanagement.user.application.port.`in`.SignInWithGoogleUseCase
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import org.springframework.stereotype.Component

@Component
class GoogleOidcUserService(
    private val signInWithGoogle: SignInWithGoogleUseCase,
) : OAuth2UserService<OidcUserRequest, OidcUser> {

    private val idTokenOnlyUserService = OidcUserService().apply { setRetrieveUserInfo { false } }

    override fun loadUser(request: OidcUserRequest): OidcUser {
        val oidcUser = checkNotNull(idTokenOnlyUserService.loadUser(request))
        val user = signInWithGoogle.signIn(SignInWithGoogleCommand(checkNotNull(oidcUser.subject), oidcUser.fullName))
        return GooglePrincipal(user.id, user.grantedAuthorities(), oidcUser)
    }
}
