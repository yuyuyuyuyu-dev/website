package dev.yuyuyuyuyu.website.nonspec

import com.microsoft.playwright.Page
import com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat
import com.microsoft.playwright.options.AriaRole
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import kotlin.test.assertEquals

@ExtendWith(Site::class)
class ProfileTest {
    @Nested
    @VisitorLocale(languageTag = "en-US")
    inner class InEnglish {
        @Test
        fun `should show the GitHub profile fetched from its repository`(
            page: Page,
            externalServers: ExternalServers,
        ) {
            // Arrange
            externalServers.serveReadme(
                workName = "yuyuyuyuyu-dev",
                readme =
                    """
                    ## Fetched profile

                    - [Support page](https://support.example/)
                    """.trimIndent(),
            )

            // Act
            page.navigate("/")

            // Assert
            assertThat(
                page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("Fetched profile")),
            ).isAttached()
            assertThat(page.getByRole(AriaRole.LINK, Page.GetByRoleOptions().setName("Support page"))).isAttached()
        }
    }

    @Nested
    @VisitorLocale(languageTag = "ja-JP")
    inner class InJapanese {
        @Test
        fun `should show the translated GitHub profile kept in the site instead of fetching it`(
            page: Page,
            externalServers: ExternalServers,
        ) {
            // Arrange
            externalServers.serveImage(urlPattern = Regex("^https://ko-fi\\.com/img/"), width = 223, height = 30)
            externalServers.serveImage(urlPattern = Regex("^https://img\\.shields\\.io/"), width = 172, height = 28)

            // Act
            page.navigate("/")
            assertThat(
                page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("支援").setExact(true)),
            ).isAttached()
            page.mouse().wheel(0.0, 100_000.0)

            // Assert
            assertThat(page.getByRole(AriaRole.IMG, Page.GetByRoleOptions().setName("Ko-fiで支援する"))).isVisible()
            assertThat(
                page.getByRole(AriaRole.IMG, Page.GetByRoleOptions().setName("GitHub Sponsorsで支援する")),
            ).isVisible()
            assertEquals(
                expected = emptyList(),
                actual = externalServers.requestedUrls.filter { it.startsWith("https://raw.githubusercontent.com/") },
            )
        }
    }
}
