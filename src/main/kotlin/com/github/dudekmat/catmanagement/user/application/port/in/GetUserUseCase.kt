package com.github.dudekmat.catmanagement.user.application.port.`in`

import com.github.dudekmat.catmanagement.user.application.domain.model.User

interface GetUserUseCase {
    fun getUser(id: Long): User
}
