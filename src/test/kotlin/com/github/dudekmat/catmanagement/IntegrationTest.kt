package com.github.dudekmat.catmanagement

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.simple.JdbcClient
import java.util.concurrent.atomic.AtomicInteger

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = [
        "app.admin.username=root", "app.admin.password=${TestClient.PASSWORD}",
        "server.servlet.session.cookie.secure=false", "app.google.client-id=", "app.google.client-secret=",
    ],
)
@Import(PostgresContainer::class)
abstract class IntegrationTest {

    @LocalServerPort
    protected var port = 0

    @Autowired
    protected lateinit var jdbc: JdbcClient

    protected fun client() = TestClient(port)

    protected fun uniqueName() = "user${counter.incrementAndGet()}"

    protected fun viewer(username: String = uniqueName()) =
        client().also { check(it.register(username).status == 201) }

    protected fun admin() = client().also { check(it.login("root").status == 200) }

    protected fun food(name: String, vararg overrides: Pair<String, Any?>): Map<String, Any?> = mapOf(
        "name" to name, "typeId" to typeId("Wet"), "price" to 12.5, "rating" to 4, "imageUrl" to null,
        "netMassGrams" to 400, "proteinPercent" to null, "carbohydratesPercent" to null, "fatPercent" to null,
    ) + overrides

    protected fun typeId(name: String): Long =
        jdbc.sql("select id from food_type where name = ?").param(name).query(Long::class.java).single()

    private companion object {
        val counter = AtomicInteger()
    }
}
