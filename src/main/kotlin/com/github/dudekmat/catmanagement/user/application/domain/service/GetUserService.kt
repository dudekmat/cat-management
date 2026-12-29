package com.github.dudekmat.catmanagement.user.application.domain.service

import com.github.dudekmat.catmanagement.common.UseCase
import com.github.dudekmat.catmanagement.common.error.NotFoundException
import com.github.dudekmat.catmanagement.user.application.port.`in`.GetUserUseCase
import com.github.dudekmat.catmanagement.user.application.port.out.LoadUserPort
import org.springframework.transaction.annotation.Transactional

@UseCase
@Transactional(readOnly = true)
class GetUserService(private val loadUser: LoadUserPort) : GetUserUseCase {
    override fun getUser(id: Long) = loadUser.loadById(id) ?: throw NotFoundException("User")
}
