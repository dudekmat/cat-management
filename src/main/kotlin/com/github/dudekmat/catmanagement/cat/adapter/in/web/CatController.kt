package com.github.dudekmat.catmanagement.cat.adapter.`in`.web

import com.github.dudekmat.catmanagement.cat.application.domain.model.Cat
import com.github.dudekmat.catmanagement.cat.application.port.`in`.CatProfileCommand
import com.github.dudekmat.catmanagement.cat.application.port.`in`.CreateCatUseCase
import com.github.dudekmat.catmanagement.cat.application.port.`in`.DeleteCatUseCase
import com.github.dudekmat.catmanagement.cat.application.port.`in`.GetCatsUseCase
import com.github.dudekmat.catmanagement.cat.application.port.`in`.UpdateCatUseCase
import com.github.dudekmat.catmanagement.common.DEFAULT_PAGE_SIZE
import com.github.dudekmat.catmanagement.common.PageRequest
import com.github.dudekmat.catmanagement.common.PagedResult
import com.github.dudekmat.catmanagement.common.security.AppPrincipal
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.math.BigDecimal
import java.time.LocalDate
import java.time.ZoneId

@RestController
@RequestMapping("/api/cats")
class CatController(
    private val getCats: GetCatsUseCase,
    private val createCat: CreateCatUseCase,
    private val updateCat: UpdateCatUseCase,
    private val deleteCat: DeleteCatUseCase,
) {
    @GetMapping
    fun list(
        @AuthenticationPrincipal principal: AppPrincipal,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "$DEFAULT_PAGE_SIZE") size: Int,
    ): PagedResult<CatResponse> = getCats.listCats(principal.userId, PageRequest(page, size)).map { it.toResponse() }

    @GetMapping("/{id}")
    fun get(@AuthenticationPrincipal principal: AppPrincipal, @PathVariable id: Long) =
        getCats.getCat(principal.userId, id).toResponse()

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@AuthenticationPrincipal principal: AppPrincipal, @RequestBody body: CatRequest) =
        createCat.createCat(principal.userId, body.toCommand()).toResponse()

    @PutMapping("/{id}")
    fun update(
        @AuthenticationPrincipal principal: AppPrincipal,
        @PathVariable id: Long,
        @RequestBody body: CatRequest,
    ) = updateCat.updateCat(principal.userId, id, body.toCommand()).toResponse()

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@AuthenticationPrincipal principal: AppPrincipal, @PathVariable id: Long) =
        deleteCat.deleteCat(principal.userId, id)
}

data class CatRequest(
    val name: String,
    val breed: String?,
    val birthDate: LocalDate?,
    val weightKg: BigDecimal?,
    val notes: String?,
    val zone: ZoneId,
) {
    fun toCommand() = CatProfileCommand(name, breed, birthDate, weightKg, notes, zone)
}

data class CatResponse(
    val id: Long,
    val name: String,
    val breed: String?,
    val birthDate: LocalDate?,
    val weightKg: BigDecimal?,
    val notes: String?,
)

private fun Cat.toResponse() = CatResponse(
    id = checkNotNull(id),
    name = profile.name,
    breed = profile.breed,
    birthDate = profile.birthDate,
    weightKg = profile.weightKg,
    notes = profile.notes,
)
