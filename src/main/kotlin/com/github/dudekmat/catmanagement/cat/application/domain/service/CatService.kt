package com.github.dudekmat.catmanagement.cat.application.domain.service

import com.github.dudekmat.catmanagement.cat.application.domain.model.Cat
import com.github.dudekmat.catmanagement.cat.application.domain.model.CatProfile
import com.github.dudekmat.catmanagement.cat.application.port.`in`.CatProfileCommand
import com.github.dudekmat.catmanagement.cat.application.port.`in`.CreateCatUseCase
import com.github.dudekmat.catmanagement.cat.application.port.`in`.DeleteCatUseCase
import com.github.dudekmat.catmanagement.cat.application.port.`in`.GetCatsUseCase
import com.github.dudekmat.catmanagement.cat.application.port.`in`.UpdateCatUseCase
import com.github.dudekmat.catmanagement.cat.application.port.out.DeleteCatPort
import com.github.dudekmat.catmanagement.cat.application.port.out.LoadCatPort
import com.github.dudekmat.catmanagement.cat.application.port.out.LoadFeedingsPort
import com.github.dudekmat.catmanagement.cat.application.port.out.SaveCatPort
import com.github.dudekmat.catmanagement.common.PageRequest
import com.github.dudekmat.catmanagement.common.UseCase
import com.github.dudekmat.catmanagement.common.error.NotFoundException
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@UseCase
@Transactional
class CatService(
    private val loadCat: LoadCatPort,
    private val saveCat: SaveCatPort,
    private val deleteCat: DeleteCatPort,
    private val loadFeedings: LoadFeedingsPort,
    private val clock: Clock,
) : CreateCatUseCase, UpdateCatUseCase, DeleteCatUseCase, GetCatsUseCase {

    override fun createCat(ownerId: Long, command: CatProfileCommand): Cat =
        saveCat.saveCat(Cat.create(ownerId, command.toProfile(), command.zone, clock.instant()))

    override fun updateCat(ownerId: Long, catId: Long, command: CatProfileCommand): Cat {
        val cat = loadCat.loadAndLockCat(ownerId, catId) ?: throw NotFoundException("Cat")
        return saveCat.saveCat(
            cat.updateProfile(command.toProfile(), loadFeedings.loadFirstFedAt(catId), command.zone, clock.instant()),
        )
    }

    override fun deleteCat(ownerId: Long, catId: Long) {
        if (!deleteCat.deleteCat(ownerId, catId)) throw NotFoundException("Cat")
    }

    @Transactional(readOnly = true)
    override fun getCat(ownerId: Long, catId: Long) = loadCat.loadCat(ownerId, catId) ?: throw NotFoundException("Cat")

    @Transactional(readOnly = true)
    override fun listCats(ownerId: Long, page: PageRequest) = loadCat.loadCats(ownerId, page)

    private fun CatProfileCommand.toProfile() = CatProfile(name, breed, birthDate, weightKg, notes)
}
