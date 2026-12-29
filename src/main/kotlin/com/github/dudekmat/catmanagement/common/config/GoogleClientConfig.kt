package com.github.dudekmat.catmanagement.common.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Condition
import org.springframework.context.annotation.ConditionContext
import org.springframework.context.annotation.Conditional
import org.springframework.context.annotation.Configuration
import org.springframework.core.type.AnnotatedTypeMetadata
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository

const val GOOGLE_REGISTRATION_ID = "google"

@Configuration
@Conditional(GoogleClientConfig.Configured::class)
class GoogleClientConfig {

    @Bean
    fun clientRegistrationRepository(
        @Value("\${app.google.client-id:}") clientId: String,
        @Value("\${app.google.client-secret:}") clientSecret: String,
    ): ClientRegistrationRepository {
        check(clientId.isNotBlank() && clientSecret.isNotBlank()) {
            "Set both GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET, or neither"
        }
        return InMemoryClientRegistrationRepository(
            CommonOAuth2Provider.GOOGLE.getBuilder(GOOGLE_REGISTRATION_ID)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .scope("openid", "profile")
                .build(),
        )
    }

    class Configured : Condition {
        override fun matches(context: ConditionContext, metadata: AnnotatedTypeMetadata) =
            listOf("app.google.client-id", "app.google.client-secret")
                .any { !context.environment.getProperty(it).isNullOrBlank() }
    }
}
