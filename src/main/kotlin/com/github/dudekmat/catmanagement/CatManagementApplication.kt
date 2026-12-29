package com.github.dudekmat.catmanagement

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class CatManagementApplication

fun main(args: Array<String>) {
    runApplication<CatManagementApplication>(*args)
}
