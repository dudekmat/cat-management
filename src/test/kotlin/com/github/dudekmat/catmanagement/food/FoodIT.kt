package com.github.dudekmat.catmanagement.food

import com.github.dudekmat.catmanagement.IntegrationTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.support.TransactionTemplate
import java.net.URLEncoder
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class FoodIT : IntegrationTest() {

    @Autowired
    lateinit var transaction: TransactionTemplate

    @Test
    fun `admin creates, reads, updates and deletes a food`() {
        val admin = admin()
        val created = admin.post("/api/foods", food("Crud Food", "proteinPercent" to 45.5))
        assertThat(created.status).isEqualTo(201)
        val path = "/api/foods/${created["id"]}"

        val updated = admin.put(path, food("Crud Food 2", "rating" to null, "price" to 9.99))
        assertThat(updated.status).isEqualTo(200)

        val read = viewer().get(path)
        assertThat(read["name"].asString()).isEqualTo("Crud Food 2")
        assertThat(read["price"].decimalValue()).isEqualByComparingTo("9.99")
        assertThat(read["rating"].isNull).isTrue()
        assertThat(read["type"]["name"].asString()).isEqualTo("Wet")
        assertThat(read["createdAt"]).isEqualTo(created["createdAt"])
        assertThat(read["modifiedAt"].isNull).isFalse()

        assertThat(admin.delete(path).status).isEqualTo(204)
        assertThat(admin.get(path).status).isEqualTo(404)
        assertThat(admin.delete(path).status).isEqualTo(404)
        assertThat(admin.put(path, food("Gone")).status).isEqualTo(404)
    }

    @Test
    fun `viewers cannot change food`() {
        val id = admin().post("/api/foods", food("Protected"))["id"]
        val viewer = viewer()
        assertThat(viewer.post("/api/foods", food("Nope")).status).isEqualTo(403)
        assertThat(viewer.put("/api/foods/$id", food("Nope")).status).isEqualTo(403)
        assertThat(viewer.delete("/api/foods/$id").status).isEqualTo(403)
        assertThat(viewer.get("/api/foods/$id")["name"].asString()).isEqualTo("Protected")
    }

    @Test
    fun `invalid food names the offending fields`() {
        val admin = admin()
        val invalid = admin.post("/api/foods", food(" ", "price" to 0, "rating" to 9))
        assertThat(invalid.status).isEqualTo(400)
        assertThat(invalid.errorFields).containsExactly("name", "price", "rating")

        val unknownType = admin.post("/api/foods", food("Typeless", "typeId" to 999_999))
        assertThat(unknownType.status).isEqualTo(422)
        assertThat(unknownType.errorFields).containsExactly("typeId")

        val tooRich = admin.post("/api/foods", food("Rich", "proteinPercent" to 60, "fatPercent" to 60))
        assertThat(tooRich.status).isEqualTo(422)

        val wrongType = admin.post("/api/foods", food("Text price", "price" to "cheap"))
        assertThat(wrongType.status).isEqualTo(400)
        assertThat(wrongType.errorFields).containsExactly("price")

        val overflow = admin.post("/api/foods", food("Overflow", "rating" to 2147483648))
        assertThat(overflow.status).isEqualTo(400)
        assertThat(overflow.errorFields).containsExactly("rating")

        val fraction = admin.post("/api/foods", food("Fraction", "rating" to 4.9))
        assertThat(fraction.status).isEqualTo(400)
        assertThat(fraction.errorFields).containsExactly("rating")
    }

    @Test
    fun `search filters, sorts and pages`() {
        val admin = admin()
        admin.post("/api/foods", food("Zoo_Alpha", "price" to 30, "rating" to 2))
        admin.post("/api/foods", food("zoo_beta", "price" to 10, "rating" to null))
        admin.post("/api/foods", food("ZOO_Gamma", "price" to 20, "rating" to 5, "typeId" to typeId("Dry")))
        admin.post("/api/foods", food("ZooXDelta"))
        val viewer = viewer()
        fun names(query: String) = viewer.get("/api/foods?name=zoo_&$query")["items"].values().map { it["name"].asString() }

        assertThat(names("sort=NAME")).containsExactly("Zoo_Alpha", "zoo_beta", "ZOO_Gamma")
        assertThat(names("sort=PRICE_ASC")).containsExactly("zoo_beta", "ZOO_Gamma", "Zoo_Alpha")
        assertThat(names("sort=PRICE_DESC")).containsExactly("Zoo_Alpha", "ZOO_Gamma", "zoo_beta")
        assertThat(names("sort=RATING")).containsExactly("ZOO_Gamma", "Zoo_Alpha", "zoo_beta")
        assertThat(names("sort=NEWEST")).containsExactly("ZOO_Gamma", "zoo_beta", "Zoo_Alpha")
        assertThat(names("typeId=${typeId("Dry")}")).containsExactly("ZOO_Gamma")
        assertThat(names("size=2&page=1")).containsExactly("ZOO_Gamma")

        val page = viewer.get("/api/foods?name=zoo_&size=2")
        assertThat(page["totalItems"].asInt()).isEqualTo(3)
        assertThat(page["totalPages"].asInt()).isEqualTo(2)
    }

    @Test
    fun `search finds names whose lower case depends on the language`() {
        admin().post("/api/foods", food("İstanbul Mix"))
        val found = viewer().get("/api/foods?name=${URLEncoder.encode("İstanbul", Charsets.UTF_8)}")
        assertThat(found["totalItems"].asInt()).isEqualTo(1)
    }

    @Test
    fun `bad query parameters are client errors`() {
        val viewer = viewer()
        listOf("size=101", "size=0", "page=-1", "sort=COLOUR", "typeId=abc").forEach {
            val response = viewer.get("/api/foods?$it")
            assertThat(response.status).describedAs(it).isEqualTo(400)
            assertThat(response.errorFields).describedAs(it).containsExactly(it.substringBefore("="))
        }
    }

    @Test
    fun `updating a food that is being deleted answers not found`() {
        val id = admin().post("/api/foods", food("Contested"))["id"].asLong()
        val admin = admin()
        Executors.newSingleThreadExecutor().use { pool ->
            val update = transaction.execute {
                jdbc.sql("delete from food where id = ?").param(id).update()
                pool.submit(Callable { admin.put("/api/foods/$id", food("Too late")) }).also { waitUntilBlocked() }
            }
            assertThat(update.get(10, TimeUnit.SECONDS).status).isEqualTo(404)
        }
    }

    private fun waitUntilBlocked() {
        repeat(100) {
            val waiting = jdbc.sql("select count(*) from pg_locks where not granted").query(Int::class.java).single()
            if (waiting > 0) return
            Thread.sleep(50)
        }
        error("The update never waited for the deletion")
    }

    @Test
    fun `food types are listed`() {
        assertThat(viewer().get("/api/food-types").body?.values()?.map { it["name"].asString() }).containsExactly("Dry", "Wet")
    }
}
