package com.github.dudekmat.catmanagement.cat.application.port.`in`

import com.github.dudekmat.catmanagement.cat.application.domain.model.Cat

interface CreateCatUseCase {
    fun createCat(ownerId: Long, command: CatProfileCommand): Cat
}
