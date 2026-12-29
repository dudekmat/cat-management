package com.github.dudekmat.catmanagement.user

import com.github.dudekmat.catmanagement.IntegrationTest
import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.RSASSASigner
import com.nimbusds.jose.jwk.JWKSet
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import com.sun.net.httpserver.HttpServer
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository
import org.springframework.web.util.UriComponentsBuilder
import java.net.InetSocketAddress
import java.net.URLDecoder
import java.net.URLEncoder
import java.time.Instant
import java.util.Date

@Import(GoogleSignInIT.FakeGoogleConfig::class)
class GoogleSignInIT : IntegrationTest() {

    @Autowired
    lateinit var authorizedClients: OAuth2AuthorizedClientService

    private fun signIn(subject: String) = client().also { client ->
        val redirect = client.get("/oauth2/authorization/google")
        assertThat(redirect.status).isEqualTo(302)
        val params = UriComponentsBuilder.fromUriString(checkNotNull(redirect.location)).build().queryParams
        assertThat(URLDecoder.decode(params.getFirst("redirect_uri"), Charsets.UTF_8))
            .isEqualTo("http://localhost:$port/login/oauth2/code/google")
        FakeGoogle.subject = subject
        FakeGoogle.nonce = URLDecoder.decode(params.getFirst("nonce"), Charsets.UTF_8)
        val state = URLEncoder.encode(URLDecoder.decode(params.getFirst("state"), Charsets.UTF_8), Charsets.UTF_8)
        val callback = client.get("/login/oauth2/code/google?code=any&state=$state")
        assertThat(callback.status).isEqualTo(302)
        assertThat(callback.location).endsWith("/").doesNotContain("error")
    }

    @Test
    fun `callback starts a normal viewer session`() {
        val client = signIn("google-1")
        val me = client.get("/api/auth/me")
        assertThat(me["displayName"].asString()).isEqualTo("Anna Kowalska")
        assertThat(me["username"].isNull).isTrue()
        assertThat(me["permissions"].values().map { it.asString() }).containsExactly("FOOD_READ")

        assertThat(client.get("/api/foods").status).isEqualTo(200)
        assertThat(client.post("/api/foods", food("Nope")).status).isEqualTo(403)
        assertThat(client.post("/api/cats", mapOf("name" to "Filemon", "zone" to "UTC")).status).isEqualTo(201)
        assertThat(signIn("google-1").get("/api/auth/me")["id"]).isEqualTo(me["id"])
        assertThat(signIn("google-2").get("/api/auth/me")["id"]).isNotEqualTo(me["id"])
    }

    @Test
    fun `Google's access tokens are not kept`() {
        signIn("google-3")
        assertThat(authorizedClients.loadAuthorizedClient<OAuth2AuthorizedClient>("google", "google-3")).isNull()
    }

    @Test
    fun `forged callback is refused`() {
        val client = client()
        val callback = client.get("/login/oauth2/code/google?code=any&state=forged")
        assertThat(callback.location).endsWith("/login?error=google")
        assertThat(client.get("/api/auth/me").status).isEqualTo(401)
        assertThat(client.get("/api/auth/providers")["google"].asBoolean()).isTrue()
    }

    @TestConfiguration(proxyBeanMethods = false)
    class FakeGoogleConfig {
        @Bean
        fun clientRegistrationRepository(): ClientRegistrationRepository = InMemoryClientRegistrationRepository(
            CommonOAuth2Provider.GOOGLE.getBuilder("google")
                .clientId(FakeGoogle.CLIENT_ID)
                .clientSecret("secret")
                .scope("openid", "profile")
                .tokenUri("${FakeGoogle.url}/token")
                .jwkSetUri("${FakeGoogle.url}/jwks")
                .userInfoUri("${FakeGoogle.url}/unavailable")
                .build(),
        )
    }
}

private object FakeGoogle {
    const val CLIENT_ID = "test-client"

    @Volatile
    var subject = ""

    @Volatile
    var nonce = ""

    private val key = RSAKeyGenerator(2048).keyID("test").generate()
    private val server = HttpServer.create(InetSocketAddress("localhost", 0), 0).apply {
        respond("/jwks") { JWKSet(key.toPublicJWK()).toString() }
        respond("/token") { """{"access_token":"a","token_type":"Bearer","expires_in":300,"id_token":"${idToken()}"}""" }
        start()
    }
    val url = "http://localhost:${server.address.port}"

    private fun HttpServer.respond(path: String, body: () -> String) = createContext(path) { exchange ->
        val bytes = body().toByteArray()
        exchange.responseHeaders.add("Content-Type", "application/json")
        exchange.sendResponseHeaders(200, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }

    private fun idToken(): String {
        val now = Instant.now()
        val claims = JWTClaimsSet.Builder()
            .issuer("https://accounts.google.com")
            .subject(subject)
            .audience(CLIENT_ID)
            .issueTime(Date.from(now))
            .expirationTime(Date.from(now.plusSeconds(300)))
            .claim("nonce", nonce)
            .claim("name", "Anna Kowalska")
            .build()
        return SignedJWT(JWSHeader.Builder(JWSAlgorithm.RS256).keyID("test").build(), claims)
            .apply { sign(RSASSASigner(key)) }
            .serialize()
    }
}
