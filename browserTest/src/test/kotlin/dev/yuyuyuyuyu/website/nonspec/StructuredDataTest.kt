package dev.yuyuyuyuyu.website.nonspec

import com.microsoft.playwright.Page
import com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat
import com.microsoft.playwright.options.AriaRole
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import kotlin.test.assertEquals

@ExtendWith(Site::class)
@VisitorLocale(languageTag = "en-US")
class StructuredDataTest {
    @Test
    fun `should tell search engines the name of the site`(page: Page) {
        // Arrange
        page.navigate("/")

        // Act
        val graph = readGraph(page = page)

        // Assert
        assertEquals(
            expected =
                listOf(
                    json(
                        text =
                            """
                        {
                          "@type": "WebSite",
                          "name": "yuyuyuyuyu.dev",
                          "url": "https://yuyuyuyuyu.dev/",
                          "publisher": { "@id": "https://yuyuyuyuyu.dev/#person" }
                        }
                        """,
                    ),
                ),
            actual = graph.filter { it.type == "WebSite" },
        )
    }

    @Test
    fun `should tell search engines who the site owner is and which accounts are theirs`(page: Page) {
        // Arrange
        page.navigate("/")

        // Act
        val graph = readGraph(page = page)

        // Assert
        assertEquals(
            expected =
                listOf(
                    json(
                        text =
                            """
                        {
                          "@type": "ProfilePage",
                          "url": "https://yuyuyuyuyu.dev/",
                          "mainEntity": {
                            "@type": "Person",
                            "@id": "https://yuyuyuyuyu.dev/#person",
                            "name": "Yu Kobayashi",
                            "alternateName": "小林 勇",
                            "url": "https://yuyuyuyuyu.dev/",
                            "image": "https://yuyuyuyuyu.dev/icon.png",
                            "description": "Yu Kobayashi is a developer tools engineer building open source tools with Kotlin, Compose Multiplatform and Android.",
                            "knowsAbout": ["Kotlin", "Compose Multiplatform for Web", "Android"],
                            "sameAs": [
                              "https://github.com/yuyuyuyuyu-dev",
                              "https://x.com/yuyuyuyuyu_dev",
                              "https://www.npmjs.com/~yu-ko-ba",
                              "https://plugins.gradle.org/u/yu-ko-ba"
                            ]
                          }
                        }
                        """,
                    ),
                ),
            actual = graph.filter { it.type == "ProfilePage" },
        )
    }

    @Test
    fun `should tell search engines that every work in the gallery is made by the site owner`(page: Page) {
        // Arrange
        page.navigate("/#/gallery")
        assertThat(page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("Works"))).isVisible()

        // Act
        val describedWorks = readGraph(page = page).filter { it.type == "SoftwareSourceCode" }

        // Assert
        assertThat(page.getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Read the README")))
            .hasCount(describedWorks.size)
        for (work in describedWorks) {
            val name = work.getValue("name").jsonPrimitive.content
            assertThat(
                page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName(name).setExact(true)),
            ).isVisible()
            assertEquals(expected = JsonPrimitive("https://yuyuyuyuyu.dev/#/gallery/$name"), actual = work["url"])
            assertEquals(
                expected = JsonPrimitive("https://github.com/yuyuyuyuyu-dev/$name"),
                actual = work["codeRepository"],
            )
            assertEquals(
                expected = json(text = """{ "@id": "https://yuyuyuyuyu.dev/#person" }"""),
                actual = work["author"],
            )
        }
    }

    private fun readGraph(page: Page): List<JsonObject> {
        val structuredData = json(text = page.locator("""script[type="application/ld+json"]""").textContent().orEmpty())
        assertEquals(expected = JsonPrimitive("https://schema.org"), actual = structuredData["@context"])
        return structuredData.getValue("@graph").jsonArray.map { it.jsonObject }
    }

    private fun json(text: String): JsonObject = Json.parseToJsonElement(text).jsonObject

    private val JsonObject.type: String
        get() = getValue("@type").jsonPrimitive.content
}
