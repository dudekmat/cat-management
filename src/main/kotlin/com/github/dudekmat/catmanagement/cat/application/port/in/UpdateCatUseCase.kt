package com.github.dudekmat.catmanagement.cat.application.port.`in`

import com.github.dudekmat.catmanagement.cat.application.domain.model.Cat

interface UpdateCatUseCase {
    fun updateCat(ownerId: Long, catId: Long, command: CatProfileCommand): Cat
}
