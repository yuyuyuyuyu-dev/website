package dev.yuyuyuyuyu.website.nonspec

import com.microsoft.playwright.Page
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@ExtendWith(Site::class)
class LinkPreviewTest {
    @Test
    fun `should give a shared link a card with the site owner's name, a description and the icon`(page: Page) {
        // Arrange
        page.navigate("/")

        // Act
        fun metaContent(selector: String): String? = page.locator("head meta[$selector]").getAttribute("content")
        val icon = page.request().get("/icon.png")

        // Assert
        assertEquals(expected = "Yu Kobayashi", actual = metaContent(selector = """property="og:title""""))
        assertEquals(expected = "yuyuyuyuyu.dev", actual = metaContent(selector = """property="og:site_name""""))
        assertEquals(expected = "https://yuyuyuyuyu.dev/", actual = metaContent(selector = """property="og:url""""))
        assertEquals(
            expected = metaContent(selector = """name="description""""),
            actual = metaContent(selector = """property="og:description""""),
        )
        assertEquals(
            expected = "https://yuyuyuyuyu.dev/icon.png",
            actual = metaContent(selector = """property="og:image""""),
        )
        assertEquals(expected = "summary", actual = metaContent(selector = """name="twitter:card""""))
        assertTrue(actual = icon.ok())
        assertContains(charSequence = icon.headers().getValue("content-type"), other = "image/png")
    }
}
