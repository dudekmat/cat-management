package com.github.dudekmat.catmanagement.cat.application.port.out

import com.github.dudekmat.catmanagement.cat.application.domain.model.Cat
import com.github.dudekmat.catmanagement.common.PageRequest
import com.github.dudekmat.catmanagement.common.PagedResult

interface LoadCatPort {
    fun loadCat(ownerId: Long, catId: Long): Cat?

    fun loadAndLockCat(ownerId: Long, catId: Long): Cat?
    fun loadCats(ownerId: Long, page: PageRequest): PagedResult<Cat>
}

interface SaveCatPort {
    fun saveCat(cat: Cat): Cat
}

interface DeleteCatPort {
    fun deleteCat(ownerId: Long, catId: Long): Boolean
}
