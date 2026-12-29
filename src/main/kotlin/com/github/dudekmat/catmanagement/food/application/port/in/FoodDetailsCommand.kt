package com.github.dudekmat.catmanagement.food.application.port.`in`

import com.github.dudekmat.catmanagement.common.validation.StorableText
import com.github.dudekmat.catmanagement.common.validation.WebUrl
import com.github.dudekmat.catmanagement.common.validation.validateSelf
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.math.BigDecimal

class FoodDetailsCommand(
    name: String,
    val typeId: Long,
    @field:DecimalMin("0.01") @field:Digits(integer = 6, fraction = 2) val price: BigDecimal,
    @field:Min(1) @field:Max(5) val rating: Int?,
    imageUrl: String?,
    @field:DecimalMin("0.01") @field:Digits(integer = 6, fraction = 2) val netMassGrams: BigDecimal?,
    @field:DecimalMin("0") @field:DecimalMax("100") @field:Digits(integer = 3, fraction = 2)
    val proteinPercent: BigDecimal?,
    @field:DecimalMin("0") @field:DecimalMax("100") @field:Digits(integer = 3, fraction = 2)
    val carbohydratesPercent: BigDecimal?,
    @field:DecimalMin("0") @field:DecimalMax("100") @field:Digits(integer = 3, fraction = 2)
    val fatPercent: BigDecimal?,
) {
    @field:NotBlank
    @field:Size(max = 100)
    @field:StorableText
    val name: String = name.trim()

    @field:Size(max = 500)
    @field:WebUrl
    val imageUrl: String? = imageUrl?.trim()?.ifEmpty { null }

    init {
        validateSelf(this)
    }
}
