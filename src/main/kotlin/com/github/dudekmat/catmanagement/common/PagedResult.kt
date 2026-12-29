package com.github.dudekmat.catmanagement.common

import com.github.dudekmat.catmanagement.common.validation.validateSelf
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min

const val DEFAULT_PAGE_SIZE = 20
const val MAX_PAGE_SIZE = 100L
private const val MAX_PAGE = 1_000_000L

data class PageRequest(
    @field:Min(0) @field:Max(MAX_PAGE) val page: Int = 0,
    @field:Min(1) @field:Max(MAX_PAGE_SIZE) val size: Int = DEFAULT_PAGE_SIZE,
) {
    init {
        validateSelf(this)
    }

    val offset: Int get() = page * size
}

data class PagedResult<T>(
    val items: List<T>,
    val page: Int,
    val size: Int,
    val totalItems: Long,
) {
    val totalPages: Int get() = ((totalItems + size - 1) / size).toInt()

    fun <R> map(transform: (T) -> R) = PagedResult(items.map(transform), page, size, totalItems)
}
