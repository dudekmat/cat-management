package com.github.dudekmat.catmanagement.common.security

import com.github.dudekmat.catmanagement.common.error.AccountChangedException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Configuration
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.servlet.HandlerInterceptor
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

const val EXPECTED_USER_HEADER = "X-Expected-User"

class ExpectedUserInterceptor : HandlerInterceptor {
    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        val expected = request.getHeader(EXPECTED_USER_HEADER) ?: return true
        val principal = SecurityContextHolder.getContext().authentication?.principal as? AppPrincipal
        if (principal?.userId?.toString() != expected) throw AccountChangedException()
        return true
    }
}

@Configuration
class ExpectedUserConfig : WebMvcConfigurer {
    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(ExpectedUserInterceptor()).addPathPatterns("/api/**").excludePathPatterns("/api/auth/**")
    }
}
