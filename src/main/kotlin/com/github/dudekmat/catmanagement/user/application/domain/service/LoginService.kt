package com.github.dudekmat.catmanagement.user.application.domain.service

import com.github.dudekmat.catmanagement.common.UseCase
import com.github.dudekmat.catmanagement.user.application.domain.model.Identity
import com.github.dudekmat.catmanagement.user.application.domain.model.User
import com.github.dudekmat.catmanagement.user.application.port.`in`.LoginCommand
import com.github.dudekmat.catmanagement.user.application.port.`in`.LoginUseCase
import com.github.dudekmat.catmanagement.user.application.port.out.LoadUserForLoginPort
import com.github.dudekmat.catmanagement.user.application.port.out.LoadUserPort
import com.github.dudekmat.catmanagement.user.application.port.out.PasswordHasherPort
import com.github.dudekmat.catmanagement.user.application.port.out.UpdateLoginAttemptsPort
import org.springframework.transaction.support.TransactionOperations
import java.time.Clock

@UseCase
class LoginService(
    private val loadUser: LoadUserPort,
    private val loadUserForLogin: LoadUserForLoginPort,
    private val updateLoginAttempts: UpdateLoginAttemptsPort,
    private val passwordHasher: PasswordHasherPort,
    private val transaction: TransactionOperations,
    private val clock: Clock,
) : LoginUseCase {

    private val hashComparedForUnknownUsers = passwordHasher.hash("no such user")

    override fun login(command: LoginCommand): User? {
        val identity = loadUser.loadByUsername(command.username)?.identity as? Identity.Password

        val passwordMatches = passwordHasher.matches(command.password, identity?.passwordHash ?: hashComparedForUnknownUsers)
        if (identity == null) return null
        return transaction.execute { recordAttempt(identity, passwordMatches) }
    }

    private fun recordAttempt(verifiedIdentity: Identity.Password, passwordMatches: Boolean): User? {
        val user = loadUserForLogin.loadAndLockByUsername(verifiedIdentity.username)
        val now = clock.instant()
        if (user == null || user.identity != verifiedIdentity || user.isLocked(now)) return null

        val updated = if (passwordMatches) user.afterSuccessfulLogin() else user.afterFailedLogin(now)
        if (updated != user) updateLoginAttempts.updateLoginAttempts(updated)
        return updated.takeIf { passwordMatches }
    }
}
