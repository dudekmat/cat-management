package com.github.dudekmat.catmanagement.user

import com.github.dudekmat.catmanagement.IntegrationTest
import com.github.dudekmat.catmanagement.TestClient
import com.github.dudekmat.catmanagement.user.application.domain.model.Role
import com.github.dudekmat.catmanagement.user.application.port.`in`.BootstrapAdminUseCase
import com.github.dudekmat.catmanagement.user.application.port.`in`.RegisterUserCommand
import com.github.dudekmat.catmanagement.user.application.port.`in`.SignInWithGoogleCommand
import com.github.dudekmat.catmanagement.user.application.port.`in`.SignInWithGoogleUseCase
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.concurrent.Callable
import java.util.concurrent.Executors

class AuthIT : IntegrationTest() {

    @Autowired
    lateinit var bootstrapAdmin: BootstrapAdminUseCase

    @Autowired
    lateinit var signInWithGoogle: SignInWithGoogleUseCase

    private fun <T> inParallel(times: Int, task: () -> T): List<T> =
        Executors.newFixedThreadPool(times).use { pool ->
            pool.invokeAll(List(times) { Callable { task() } }).map { it.get() }
        }

    @Test
    fun `registration signs in a viewer`() {
        val client = client()
        val name = uniqueName()
        val registered = client.register(" ${name.uppercase()} ")
        assertThat(registered.status).isEqualTo(201)

        val me = client.get("/api/auth/me")
        assertThat(me.status).isEqualTo(200)
        assertThat(me["username"].asString()).isEqualTo(name)
        assertThat(me["permissions"].values().map { it.asString() }).containsExactly("FOOD_READ")
    }

    @Test
    fun `registration rejects taken names and bad input`() {
        val name = uniqueName()
        viewer(name)
        val taken = client().register(name)
        assertThat(taken.status).isEqualTo(409)
        assertThat(taken.errorFields).containsExactly("username")

        val invalid = client().register("a", "correct-password")
        assertThat(invalid.status).isEqualTo(400)
        assertThat(invalid.errorFields).containsExactly("username")
    }

    @Test
    fun `parallel registrations of one name create one account`() {
        val name = uniqueName()
        assertThat(inParallel(4) { client().register(name).status }.sorted()).containsExactly(201, 409, 409, 409)
    }

    @Test
    fun `login changes the session ID and allows writing straight away`() {
        val name = uniqueName()
        val client = viewer(name)
        val before = client.cookie("JSESSIONID")
        assertThat(client.login(name).status).isEqualTo(200)
        assertThat(client.cookie("JSESSIONID")).isNotNull().isNotEqualTo(before)

        val cat = mapOf("name" to "Mruczek", "zone" to "Europe/Warsaw")
        assertThat(client.post("/api/cats", cat).status).isEqualTo(201)
    }

    @Test
    fun `logout ends the session and login works again`() {
        val name = uniqueName()
        val client = viewer(name)
        assertThat(client.post("/api/auth/logout").status).isEqualTo(204)
        assertThat(client.get("/api/auth/me").status).isEqualTo(401)
        assertThat(client.login(name).status).isEqualTo(200)
        assertThat(client.get("/api/auth/me").status).isEqualTo(200)
    }

    @Test
    fun `anonymous and CSRF failures use the API error format`() {
        val anonymous = client().get("/api/foods")
        assertThat(anonymous.status).isEqualTo(401)
        assertThat(anonymous["detail"].asString()).isEqualTo("Sign in to continue")

        val withoutToken = client().post("/api/auth/login", mapOf("username" to "a", "password" to "b"), csrf = false)
        assertThat(withoutToken.status).isEqualTo(403)
        assertThat(withoutToken["detail"].asString()).contains("CSRF")

        assertThat(client().get("/actuator/env").status).isEqualTo(401)
        assertThat(client().get("/actuator/health").status).isEqualTo(200)
    }

    @Test
    fun `malformed JSON names the missing field`() {
        val response = client().post("/api/auth/login", mapOf("username" to "anna"))
        assertThat(response.status).isEqualTo(400)
        assertThat(response.errorFields).containsExactly("password")
        assertThat(client().post("/api/auth/login", "{").status).isEqualTo(400)
    }

    @Test
    fun `fifth failure locks the account, and every failure looks the same`() {
        val name = uniqueName()
        viewer(name)
        val wrong = (1..5).map { client().login(name, "wrong-password") }
        val locked = client().login(name)
        val unknown = client().login("nobody")
        assertThat((wrong + locked + unknown).map { it.status }).containsOnly(401)
        assertThat((wrong + locked + unknown).map { it["detail"] }.distinct()).hasSize(1)

        jdbc.sql("update app_user set locked_until = now() - interval '1 second' where username = ?").param(name).update()
        assertThat(client().login(name).status).isEqualTo(200)
    }

    @Test
    fun `characters beyond the bcrypt limit are not ignored`() {
        val name = uniqueName()
        val password = "p".repeat(72)
        client().register(name, password)
        assertThat(client().login(name, password).status).isEqualTo(200)
        assertThat(client().login(name, password + "x").status).isEqualTo(401)
    }

    @Test
    fun `reported permissions are the ones the session really has`() {
        val name = uniqueName()
        val client = viewer(name)
        jdbc.sql("update app_user set role = 'ADMIN' where username = ?").param(name).update()
        assertThat(client.get("/api/auth/me")["permissions"].values().map { it.asString() }).containsExactly("FOOD_READ")
        assertThat(client.post("/api/foods", food("Too early")).status).isEqualTo(403)

        client.login(name)
        assertThat(client.get("/api/auth/me")["permissions"].values().map { it.asString() })
            .containsExactlyInAnyOrder("FOOD_READ", "FOOD_WRITE")
    }

    @Test
    fun `success resets the failure count`() {
        val name = uniqueName()
        viewer(name)
        repeat(2) {
            repeat(4) { client().login(name, "wrong-password") }
            assertThat(client().login(name).status).isEqualTo(200)
        }
    }

    @Test
    fun `parallel failures are all counted`() {
        val name = uniqueName()
        viewer(name)
        inParallel(4) { client().login(name, "wrong-password") }
        val attempts = jdbc.sql("select failed_login_attempts from app_user where username = ?")
            .param(name).query(Int::class.java).single()
        assertThat(attempts).isEqualTo(4)
    }

    @Test
    fun `admin bootstrap never takes over an existing account`() {
        bootstrapAdmin.bootstrapAdmin(RegisterUserCommand("root", "another-password"))
        assertThat(client().login("root").status).isEqualTo(200)

        val name = uniqueName()
        viewer(name)
        assertThatThrownBy { bootstrapAdmin.bootstrapAdmin(RegisterUserCommand(name, TestClient.PASSWORD)) }
            .isInstanceOf(IllegalStateException::class.java)
    }

    @Test
    fun `simultaneous first Google sign-ins share one viewer account`() {
        val users = inParallel(6) { signInWithGoogle.signIn(SignInWithGoogleCommand("parallel-subject", "Anna")) }
        assertThat(users.map { it.id }.distinct()).hasSize(1)
        assertThat(users.first().role).isEqualTo(Role.VIEWER)
    }

    @Test
    fun `Google is not offered unless configured`() {
        assertThat(client().get("/api/auth/providers")["google"].asBoolean()).isFalse()
        assertThat(client().get("/oauth2/authorization/google").status).isEqualTo(401)
    }
}
