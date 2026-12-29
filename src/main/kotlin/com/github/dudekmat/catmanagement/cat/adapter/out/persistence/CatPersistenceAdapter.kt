package com.github.dudekmat.catmanagement.cat.adapter.out.persistence

import com.github.dudekmat.catmanagement.cat.application.domain.model.Cat
import com.github.dudekmat.catmanagement.cat.application.domain.model.CatProfile
import com.github.dudekmat.catmanagement.cat.application.port.out.DeleteCatPort
import com.github.dudekmat.catmanagement.cat.application.port.out.LoadCatPort
import com.github.dudekmat.catmanagement.cat.application.port.out.SaveCatPort
import com.github.dudekmat.catmanagement.common.PageRequest
import com.github.dudekmat.catmanagement.common.PagedResult
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Component
import org.springframework.data.domain.PageRequest as SpringPageRequest

@Component
class CatPersistenceAdapter(private val cats: CatRepository) : LoadCatPort, SaveCatPort, DeleteCatPort {

    override fun loadCat(ownerId: Long, catId: Long) = cats.findByIdAndOwnerId(catId, ownerId)?.toDomain()

    override fun loadAndLockCat(ownerId: Long, catId: Long) = cats.findAndLock(catId, ownerId)?.toDomain()

    override fun loadCats(ownerId: Long, page: PageRequest): PagedResult<Cat> {
        val found = cats.findByOwnerId(ownerId, SpringPageRequest.of(page.page, page.size, Sort.by("name", "id")))
        return PagedResult(found.content.map { it.toDomain() }, page.page, page.size, found.totalElements)
    }

    override fun saveCat(cat: Cat) = cats.save(cat.toEntity()).toDomain()

    override fun deleteCat(ownerId: Long, catId: Long) = cats.deleteOwned(catId, ownerId) > 0

    private fun CatEntity.toDomain() = Cat(id, ownerId, CatProfile(name, breed, birthDate, weightKg, notes))

    private fun Cat.toEntity() = CatEntity(
        id = id,
        ownerId = ownerId,
        name = profile.name,
        breed = profile.breed,
        birthDate = profile.birthDate,
        weightKg = profile.weightKg,
        notes = profile.notes,
    )
}
