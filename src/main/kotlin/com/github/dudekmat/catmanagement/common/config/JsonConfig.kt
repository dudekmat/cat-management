package com.github.dudekmat.catmanagement.common.config

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import tools.jackson.databind.cfg.CoercionAction
import tools.jackson.databind.cfg.CoercionInputShape
import tools.jackson.databind.type.LogicalType

@Configuration
class JsonConfig {
    @Bean
    fun textMustBeText() = JsonMapperBuilderCustomizer { builder ->
        builder.withCoercionConfig(LogicalType.Textual) {
            it.setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail)
            it.setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
            it.setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
        }
    }
}
