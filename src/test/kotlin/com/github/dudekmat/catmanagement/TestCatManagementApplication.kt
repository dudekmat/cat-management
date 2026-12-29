package com.github.dudekmat.catmanagement

import org.springframework.boot.fromApplication
import org.springframework.boot.with

fun main(args: Array<String>) {
    fromApplication<CatManagementApplication>().with(PostgresContainer::class).run(*args)
}
