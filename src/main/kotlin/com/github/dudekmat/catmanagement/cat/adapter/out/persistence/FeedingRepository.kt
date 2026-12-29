package com.github.dudekmat.catmanagement.cat.adapter.out.persistence

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import java.math.BigDecimal
import java.time.Instant

interface FeedingRepository : JpaRepository<FeedingEntity, Long> {

    fun findByCatId(catId: Long, pageable: Pageable): Page<FeedingEntity>

    @Query("select min(f.fedAt) from FeedingEntity f where f.catId = :catId")
    fun findFirstFedAt(catId: Long): Instant?

    @Query(
        """
        select count(f) as feedingCount, coalesce(sum(f.amountGrams), 0) as totalGrams
        from FeedingEntity f
        where f.catId = :catId and f.fedAt >= :start and f.fedAt < :endExclusive
        """,
    )
    fun sumBetween(catId: Long, start: Instant, endExclusive: Instant): FeedingSum

    @Modifying
    @Query("delete from FeedingEntity f where f.id = :id and f.catId = :catId")
    fun deleteFromCat(id: Long, catId: Long): Int
}

interface FeedingSum {
    val feedingCount: Long
    val totalGrams: BigDecimal
}
