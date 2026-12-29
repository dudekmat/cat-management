package com.github.dudekmat.catmanagement

import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.net.CookieManager
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

data class TestResponse(val status: Int, val body: JsonNode?, val location: String?) {
    operator fun get(field: String): JsonNode = checkNotNull(body?.get(field)) { "No '$field' in $body" }
    val errorFields: List<String> get() = body?.get("errors")?.values()?.map { it["field"].asString() }.orEmpty()
}

class TestClient(port: Int) {

    private val base = "http://localhost:$port"
    private val cookies = CookieManager()
    private val http = HttpClient.newBuilder().cookieHandler(cookies).followRedirects(HttpClient.Redirect.NEVER).build()
    private val json = JsonMapper.builder().build()

    fun cookie(name: String): String? = cookies.cookieStore.cookies.firstOrNull { it.name == name }?.value

    fun get(path: String) = send("GET", path, null, csrf = false)
    var expectedUser: Long? = null

    fun post(path: String, body: Any? = null, csrf: Boolean = true) = send("POST", path, body, csrf)
    fun put(path: String, body: Any) = send("PUT", path, body, csrf = true)
    fun delete(path: String) = send("DELETE", path, null, csrf = true)

    fun register(username: String, password: String = PASSWORD) =
        post("/api/auth/register", mapOf("username" to username, "password" to password))

    fun login(username: String, password: String = PASSWORD) =
        post("/api/auth/login", mapOf("username" to username, "password" to password))

    private fun send(method: String, path: String, body: Any?, csrf: Boolean): TestResponse {
        val request = HttpRequest.newBuilder(URI(if (path.startsWith("http")) path else base + path))
        if (csrf) {
            if (cookie("XSRF-TOKEN").isNullOrEmpty()) get("/api/auth/csrf")
            request.header("X-XSRF-TOKEN", checkNotNull(cookie("XSRF-TOKEN")))
        }
        expectedUser?.let { request.header("X-Expected-User", it.toString()) }
        val publisher = when (body) {
            null -> HttpRequest.BodyPublishers.noBody()
            is String -> HttpRequest.BodyPublishers.ofString(body)
            else -> HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))
        }
        if (body != null) request.header("Content-Type", "application/json")
        val response = http.send(request.method(method, publisher).build(), HttpResponse.BodyHandlers.ofString())
        val isJson = response.headers().firstValue("Content-Type").orElse("").contains("json")
        return TestResponse(
            status = response.statusCode(),
            body = if (isJson) json.readTree(response.body()) else null,
            location = response.headers().firstValue("Location").orElse(null),
        )
    }

    companion object {
        const val PASSWORD = "correct-password"
    }
}
