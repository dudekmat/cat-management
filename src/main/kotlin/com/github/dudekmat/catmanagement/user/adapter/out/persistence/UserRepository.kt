package com.github.dudekmat.catmanagement.user.adapter.out.persistence

import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query

interface UserRepository : JpaRepository<UserEntity, Long> {

    fun findByUsername(username: String): UserEntity?

    fun findByGoogleSubject(googleSubject: String): UserEntity?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UserEntity u where u.username = :username")
    fun findAndLockByUsername(username: String): UserEntity?

    @Modifying
    @Query(
        nativeQuery = true,
        value = """
            INSERT INTO app_user (username, password_hash, google_subject, display_name, role)
            VALUES (:username, :passwordHash, :googleSubject, :displayName, :role)
            ON CONFLICT DO NOTHING
        """,
    )
    fun insertIfAbsent(
        username: String?,
        passwordHash: String?,
        googleSubject: String?,
        displayName: String,
        role: String,
    ): Int
}
