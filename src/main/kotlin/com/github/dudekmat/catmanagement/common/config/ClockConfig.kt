package com.github.dudekmat.catmanagement.common.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock
import java.time.Duration
import java.time.temporal.ChronoUnit

@Configuration
class ClockConfig {
    @Bean
    fun clock(): Clock = Clock.tick(Clock.systemUTC(), POSTGRES_PRECISION)

    private companion object {
        val POSTGRES_PRECISION: Duration = Duration.of(1, ChronoUnit.MICROS)
    }
}
