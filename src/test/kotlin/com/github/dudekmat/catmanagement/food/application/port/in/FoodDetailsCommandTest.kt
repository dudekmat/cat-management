package com.github.dudekmat.catmanagement.food.application.port.`in`

import com.github.dudekmat.catmanagement.common.error.BusinessRuleException
import com.github.dudekmat.catmanagement.common.error.InvalidInputException
import com.github.dudekmat.catmanagement.food.application.domain.model.Nutrition
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.assertj.core.api.Assertions.catchThrowableOfType
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class FoodDetailsCommandTest {

    private fun command(
        name: String = "Macs",
        price: String = "10.00",
        rating: Int? = null,
        imageUrl: String? = null,
        protein: String? = null,
    ) = FoodDetailsCommand(name, 1, BigDecimal(price), rating, imageUrl, null, protein?.let(::BigDecimal), null, null)

    private fun invalidFields(create: () -> Unit) =
        catchThrowableOfType(InvalidInputException::class.java) { create() }?.errors?.map { it.field }

    @Test
    fun `reports every invalid field at once`() {
        assertThat(invalidFields { command(name = " ", price = "0", rating = 6, imageUrl = "x", protein = "100.01") })
            .containsExactly("imageUrl", "name", "price", "proteinPercent", "rating")
    }

    @Test
    fun `rejects more decimal places than can be stored`() {
        assertThat(invalidFields { command(price = "1.999") }).containsExactly("price")
    }

    @Test
    fun `accepts only web image URLs`() {
        assertThat(command(imageUrl = "https://example.com/a.jpg").imageUrl).isEqualTo("https://example.com/a.jpg")
        assertThat(command(imageUrl = " ").imageUrl).isNull()
        assertThat(invalidFields { command(imageUrl = "javascript:alert(1)") }).containsExactly("imageUrl")
        assertThat(invalidFields { command(imageUrl = "https://") }).containsExactly("imageUrl")
    }

    @Test
    fun `nutrition cannot exceed 100 percent in total`() {
        Nutrition(BigDecimal("50"), null, BigDecimal("50"))
        assertThatThrownBy { Nutrition(BigDecimal("50"), BigDecimal("0.01"), BigDecimal("50")) }
            .isInstanceOf(BusinessRuleException::class.java)
    }
}
