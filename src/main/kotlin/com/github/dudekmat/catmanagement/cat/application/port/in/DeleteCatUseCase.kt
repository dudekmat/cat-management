package com.github.dudekmat.catmanagement.cat.application.port.`in`

interface DeleteCatUseCase {
    fun deleteCat(ownerId: Long, catId: Long)
}
