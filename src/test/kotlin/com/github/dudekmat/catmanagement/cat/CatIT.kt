package com.github.dudekmat.catmanagement.cat

import com.github.dudekmat.catmanagement.IntegrationTest
import com.github.dudekmat.catmanagement.TestClient
import com.github.dudekmat.catmanagement.cat.application.domain.model.Feeding
import com.github.dudekmat.catmanagement.cat.application.port.out.SaveFeedingPort
import com.github.dudekmat.catmanagement.common.error.NotFoundException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class CatIT : IntegrationTest() {

    @Autowired
    lateinit var saveFeeding: SaveFeedingPort

    private fun cat(name: String = "Mruczek", vararg extra: Pair<String, Any?>) =
        mapOf("name" to name, "zone" to "Europe/Warsaw") + extra

    private fun TestClient.newCat(vararg extra: Pair<String, Any?>): String {
        val created = post("/api/cats", cat(extra = extra))
        check(created.status == 201)
        return "/api/cats/${created["id"]}"
    }

    private fun newFood(name: String) = admin().post("/api/foods", food(name))["id"].asLong()

    private fun TestClient.feed(cat: String, foodId: Long, fedAt: String, grams: Any = 50) = post(
        "$cat/feedings",
        mapOf("foodId" to foodId, "amountGrams" to grams, "fedAt" to fedAt, "zone" to "Europe/Warsaw"),
    )

    @Test
    fun `owner manages cats`() {
        val owner = viewer()
        val path = owner.newCat("breed" to "Persian", "birthDate" to "2020-05-01", "weightKg" to 4.25)
        owner.post("/api/cats", cat("Alojzy"))
        assertThat(owner.get("/api/cats")["items"].values().map { it["name"].asString() }).containsExactly("Alojzy", "Mruczek")

        assertThat(owner.put(path, cat("Filemon", "notes" to "Likes boxes")).status).isEqualTo(200)
        val read = owner.get(path)
        assertThat(read["name"].asString()).isEqualTo("Filemon")
        assertThat(read["breed"].isNull).isTrue()

        assertThat(owner.delete(path).status).isEqualTo(204)
        assertThat(owner.get(path).status).isEqualTo(404)
    }

    @Test
    fun `invalid cats are refused`() {
        val owner = viewer()
        val tomorrow = LocalDate.now().plusDays(2).toString()
        assertThat(owner.post("/api/cats", cat("Future", "birthDate" to tomorrow)).errorFields).containsExactly("birthDate")
        assertThat(owner.post("/api/cats", cat("Old", "birthDate" to "0024-01-01")).errorFields).containsExactly("birthDate")
        assertThat(owner.post("/api/cats", cat("Heavy", "weightKg" to 100)).errorFields).containsExactly("weightKg")
        assertThat(owner.post("/api/cats", mapOf("name" to "A", "zone" to "Mars/Base")).status).isEqualTo(400)
    }

    @Test
    fun `an unchanged birth date survives editing from a zone where it is still yesterday`() {
        val east = ZoneId.of("Pacific/Kiritimati")
        val bornToday = "birthDate" to LocalDate.now(east).toString()
        val owner = viewer()
        val path = owner.newCat(bornToday, "zone" to east.id)
        assertThat(owner.put(path, cat("Renamed", bornToday, "zone" to "Etc/GMT+12")).status).isEqualTo(200)
        assertThat(owner.post("/api/cats", cat("New", bornToday, "zone" to "Etc/GMT+12")).errorFields).containsExactly("birthDate")
    }

    @Test
    fun `numbers and booleans are not text`() {
        listOf(false, 12, 1.5).forEach {
            assertThat(viewer().post("/api/cats", mapOf("name" to it, "zone" to "UTC")).errorFields).containsExactly("name")
        }
    }

    @Test
    fun `a window showing the previous user cannot write into the new account`() {
        val browser = viewer()
        val firstUser = browser.get("/api/auth/me")["id"].asLong()
        browser.expectedUser = firstUser
        assertThat(browser.post("/api/cats", cat()).status).isEqualTo(201)

        assertThat(browser.register(uniqueName()).status).isEqualTo(201)
        assertThat(browser.post("/api/cats", cat("Private draft")).status).isEqualTo(412)
        assertThat(browser.get("/api/cats").status).isEqualTo(412)
        browser.expectedUser = null
        assertThat(browser.get("/api/cats")["totalItems"].asInt()).isZero()
    }

    @Test
    fun `text PostgreSQL cannot store is refused`() {
        val nul = "a\u0000b"
        val owner = viewer()
        assertThat(owner.post("/api/cats", cat(nul, "breed" to nul, "notes" to nul)).errorFields)
            .containsExactly("breed", "name", "notes")
        assertThat(admin().post("/api/foods", food(nul)).errorFields).containsExactly("name")
        assertThat(owner.get("/api/foods?name=a%00b").errorFields).containsExactly("name")
        assertThat(client().login(nul).errorFields).containsExactly("username")
    }

    @Test
    fun `other users' cats look like they do not exist`() {
        val owner = viewer()
        val path = owner.newCat()
        val foodId = newFood("Private food")
        val feeding = owner.feed(path, foodId, "2026-06-01T10:00:00Z")["id"]

        val stranger = viewer()
        assertThat(stranger.get("/api/cats")["totalItems"].asInt()).isZero()
        val statuses = listOf(
            stranger.get(path),
            stranger.put(path, cat("Stolen")),
            stranger.delete(path),
            stranger.get("$path/feedings"),
            stranger.feed(path, foodId, "2026-06-01T10:00:00Z"),
            stranger.delete("$path/feedings/$feeding"),
            stranger.get("$path/feedings/daily-summary?date=2026-06-01&zone=UTC"),
        ).map { it.status }
        assertThat(statuses).containsOnly(404)
        assertThat(owner.get("$path/feedings")["totalItems"].asInt()).isEqualTo(1)
    }

    @Test
    fun `a feeding can be deleted only through its own cat`() {
        val owner = viewer()
        val first = owner.newCat()
        val second = owner.newCat()
        val feeding = owner.feed(first, newFood("Mismatch"), "2026-06-01T10:00:00Z")["id"]
        assertThat(owner.delete("$second/feedings/$feeding").status).isEqualTo(404)
        assertThat(owner.delete("$first/feedings/$feeding").status).isEqualTo(204)
    }

    @Test
    fun `feedings are listed newest first`() {
        val owner = viewer()
        val path = owner.newCat()
        val foodId = newFood("Ordered")
        listOf("2026-06-02T10:00:00Z", "2026-06-03T10:00:00Z", "2026-06-01T10:00:00Z").forEach { owner.feed(path, foodId, it) }
        assertThat(owner.get("$path/feedings?size=2")["items"].values().map { it["fedAt"].asString() })
            .containsExactly("2026-06-03T10:00:00Z", "2026-06-02T10:00:00Z")
    }

    @Test
    fun `history keeps the food name after rename and deletion`() {
        val owner = viewer()
        val path = owner.newCat()
        val foodId = newFood("Original name")
        owner.feed(path, foodId, "2026-06-01T10:00:00Z")
        admin().put("/api/foods/$foodId", food("New name"))
        admin().delete("/api/foods/$foodId")

        val feeding = owner.get("$path/feedings")["items"][0]
        assertThat(feeding["foodName"].asString()).isEqualTo("Original name")
        assertThat(feeding["foodId"].isNull).isTrue()
        assertThat(owner.feed(path, foodId, "2026-06-01T10:00:00Z").status).isEqualTo(404)
    }

    @Test
    fun `food deleted while a feeding is being saved counts as not found`() {
        val catId = viewer().newCat().substringAfterLast("/").toLong()
        assertThatThrownBy {
            saveFeeding.saveFeeding(Feeding(null, catId, 999_999, "Gone", BigDecimal.TEN, Instant.now()))
        }.isInstanceOf(NotFoundException::class.java)
    }

    @Test
    fun `feeding and birth dates stay consistent`() {
        val owner = viewer()
        val path = owner.newCat("birthDate" to "2026-06-01")
        val foodId = newFood("Dates")
        assertThat(owner.feed(path, foodId, "2026-05-31T10:00:00Z").errorFields).containsExactly("fedAt")
        assertThat(owner.feed(path, foodId, Instant.now().plusSeconds(3600).toString()).errorFields).containsExactly("fedAt")
        assertThat(owner.feed(path, foodId, "2026-06-02T10:00:00Z", grams = 0).errorFields).containsExactly("amountGrams")

        assertThat(owner.feed(path, foodId, "2026-06-02T10:00:00Z").status).isEqualTo(201)
        assertThat(owner.put(path, cat("Mruczek", "birthDate" to "2026-06-03")).errorFields).containsExactly("birthDate")
        assertThat(owner.put(path, cat("Mruczek", "birthDate" to "2026-06-02")).status).isEqualTo(200)
    }

    @Test
    fun `daily total covers the whole local day when clocks change`() {
        val owner = viewer()
        val path = owner.newCat()
        val foodId = newFood("Clock change")
        owner.feed(path, foodId, "2026-10-24T21:59:59Z", grams = 1000)
        owner.feed(path, foodId, "2026-10-24T22:00:00Z", grams = 20.5)
        owner.feed(path, foodId, "2026-10-25T22:59:59Z", grams = 30)
        owner.feed(path, foodId, "2026-10-25T23:00:00Z", grams = 1000)

        val summary = owner.get("$path/feedings/daily-summary?date=2026-10-25&zone=Europe/Warsaw")
        assertThat(summary["feedingCount"].asInt()).isEqualTo(2)
        assertThat(summary["totalGrams"].decimalValue()).isEqualByComparingTo("50.5")

        val empty = owner.get("$path/feedings/daily-summary?date=2025-01-01&zone=Europe/Warsaw")
        assertThat(empty["totalGrams"].decimalValue()).isEqualByComparingTo("0")
        assertThat(owner.get("$path/feedings/daily-summary?date=2026-10-25&zone=Mars/Base").errorFields).containsExactly("zone")
        assertThat(owner.get("$path/feedings/daily-summary?zone=UTC").errorFields).containsExactly("date")
        assertThat(owner.get("$path/feedings/daily-summary?date=1000-01-01&zone=UTC").status).isEqualTo(400)
    }
}
