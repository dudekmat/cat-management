package com.github.dudekmat.catmanagement.user.application.domain.service

import com.github.dudekmat.catmanagement.common.UseCase
import com.github.dudekmat.catmanagement.user.application.domain.model.Identity
import com.github.dudekmat.catmanagement.user.application.domain.model.NewUser
import com.github.dudekmat.catmanagement.user.application.domain.model.Role
import com.github.dudekmat.catmanagement.user.application.domain.model.User
import com.github.dudekmat.catmanagement.user.application.port.`in`.SignInWithGoogleCommand
import com.github.dudekmat.catmanagement.user.application.port.`in`.SignInWithGoogleUseCase
import com.github.dudekmat.catmanagement.user.application.port.out.CreateUserPort
import com.github.dudekmat.catmanagement.user.application.port.out.LoadUserPort
import org.springframework.transaction.annotation.Transactional

@UseCase
@Transactional
class SignInWithGoogleService(
    private val loadUser: LoadUserPort,
    private val createUser: CreateUserPort,
) : SignInWithGoogleUseCase {

    override fun signIn(command: SignInWithGoogleCommand): User =
        loadUser.loadByGoogleSubject(command.subject)
            ?: createUser.createIfAbsent(
                NewUser(Identity.Google(command.subject), command.displayName, Role.VIEWER),
            )
            ?: checkNotNull(loadUser.loadByGoogleSubject(command.subject))
}
