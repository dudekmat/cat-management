package com.github.dudekmat.catmanagement.cat.adapter.out.persistence

import jakarta.persistence.LockModeType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query

interface CatRepository : JpaRepository<CatEntity, Long> {

    fun findByIdAndOwnerId(id: Long, ownerId: Long): CatEntity?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CatEntity c where c.id = :id and c.ownerId = :ownerId")
    fun findAndLock(id: Long, ownerId: Long): CatEntity?

    fun findByOwnerId(ownerId: Long, pageable: Pageable): Page<CatEntity>

    @Modifying
    @Query("delete from CatEntity c where c.id = :id and c.ownerId = :ownerId")
    fun deleteOwned(id: Long, ownerId: Long): Int
}
