package dev.yuyuyuyuyu.website.nonspec

import com.microsoft.playwright.Locator
import com.microsoft.playwright.Page
import com.microsoft.playwright.Route
import com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat
import com.microsoft.playwright.options.AriaRole
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import kotlin.test.assertEquals

@ExtendWith(Site::class)
class WorkPageTest {
    @Nested
    @VisitorLocale(languageTag = "en-US")
    inner class InEnglish {
        @Test
        fun `should show the README fetched from the repository`(
            page: Page,
            externalServers: ExternalServers,
        ) {
            // Arrange
            externalServers.serveReadme(
                workName = "ComposePWA",
                readme =
                    """
                    # Fetched README

                    The body of the fetched README.
                    """.trimIndent(),
            )

            // Act
            page.navigate("/#/gallery/ComposePWA")

            // Assert
            assertThat(page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("Fetched README"))).isVisible()
            assertThat(page.getByText("The body of the fetched README.")).isVisible()
        }

        @Test
        fun `should say so when the README cannot be fetched`(
            page: Page,
            externalServers: ExternalServers,
        ) {
            // Arrange
            externalServers.failReadme(workName = "ComposePWA")

            // Act
            page.navigate("/#/gallery/ComposePWA")

            // Assert
            assertThat(page.getByText("The README could not be loaded.")).isVisible()
        }

        @Test
        fun `should show the badge images of the README, linked or not`(
            page: Page,
            externalServers: ExternalServers,
        ) {
            // Arrange
            externalServers.serveReadme(
                workName = "ComposePWA",
                readme =
                    """
                    # ComposePWA

                    ![Plain](https://badges.example/plain.svg)
                    [![Linked](https://badges.example/linked.svg)](https://example.com/linked)
                    <a href="https://example.com/html"><img src="https://badges.example/html.svg" alt="Html"></a>

                    <img width="300" alt="Screenshot" src="https://badges.example/screenshot.svg" />

                    """.trimIndent(),
            )
            externalServers.serveImage(url = "https://badges.example/plain.svg", width = 90, height = 20)
            externalServers.serveImage(url = "https://badges.example/linked.svg", width = 90, height = 20)
            externalServers.serveImage(url = "https://badges.example/html.svg", width = 120, height = 20)
            externalServers.serveImage(url = "https://badges.example/screenshot.svg", width = 1200, height = 600)

            // Act
            page.navigate("/#/gallery/ComposePWA")

            // Assert
            assertImageSizes(
                page = page,
                expectedSizes =
                    listOf(
                        ImageSize(description = "Plain", width = 90.0, height = 20.0),
                        ImageSize(description = "Linked", width = 90.0, height = 20.0),
                        ImageSize(description = "Html", width = 120.0, height = 20.0),
                        ImageSize(description = "Screenshot", width = 300.0, height = 150.0),
                    ),
            )
        }

        @Test
        fun `should show the badge images in a table of the README`(
            page: Page,
            externalServers: ExternalServers,
        ) {
            // Arrange
            externalServers.serveReadme(
                workName = "ComposePWA",
                readme =
                    """
                    # ComposePWA

                    | Plain | Linked |
                    | --- | --- |
                    | ![In a cell](https://badges.example/plain.svg) | [![In a linked cell](https://badges.example/linked.svg)](https://example.com/linked) |

                    """.trimIndent(),
            )
            externalServers.serveImage(url = "https://badges.example/plain.svg", width = 90, height = 20)
            externalServers.serveImage(url = "https://badges.example/linked.svg", width = 120, height = 20)

            // Act
            page.navigate("/#/gallery/ComposePWA")

            // Assert
            assertImageSizes(
                page = page,
                expectedSizes =
                    listOf(
                        ImageSize(description = "In a cell", width = 90.0, height = 20.0),
                        ImageSize(description = "In a linked cell", width = 120.0, height = 20.0),
                    ),
            )
        }

        @Test
        fun `should show the description of a badge image that cannot be loaded as its link`(
            page: Page,
            externalServers: ExternalServers,
        ) {
            // Arrange
            externalServers.serveReadme(
                workName = "ComposePWA",
                readme =
                    """
                    # ComposePWA

                    [![Unloadable](https://badges.example/missing.svg)](https://example.com/linked)
                    """.trimIndent(),
            )

            // Act
            page.navigate("/#/gallery/ComposePWA")

            // Assert
            assertThat(page.getByRole(AriaRole.LINK, Page.GetByRoleOptions().setName("Unloadable"))).isVisible()
        }

        @Test
        fun `should read the HTML of the README as a browser does`(
            page: Page,
            externalServers: ExternalServers,
        ) {
            // Arrange
            externalServers.serveReadme(
                workName = "ComposePWA",
                readme =
                    """
                    # ComposePWA

                    <img width=300 alt='Unquoted &#x26; sized' src=https://badges.example/unquoted.svg>

                    """.trimIndent(),
            )
            externalServers.serveImage(url = "https://badges.example/unquoted.svg", width = 1200, height = 600)

            // Act
            page.navigate("/#/gallery/ComposePWA")

            // Assert
            assertImageSizes(
                page = page,
                expectedSizes = listOf(ImageSize(description = "Unquoted & sized", width = 300.0, height = 150.0)),
            )
        }

        @Test
        fun `should scroll to the heading that a README link points to`(
            page: Page,
            externalServers: ExternalServers,
        ) {
            // Arrange
            externalServers.serveReadme(
                workName = "ComposePWA",
                readme =
                    listOf(
                        "# ComposePWA",
                        "",
                        "- [Far away heading](#far-away-heading)",
                        "",
                        *Array(80) { index -> "Filler $index\n" },
                        "## Far away heading",
                        "",
                    ).joinToString(separator = "\n"),
            )
            page.navigate("/#/gallery/ComposePWA")
            val farAwayHeading = page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("Far away heading"))
            assertThat(farAwayHeading).isAttached()
            assertThat(farAwayHeading).not().isInViewport()

            // Act
            page
                .getByRole(AriaRole.LINK, Page.GetByRoleOptions().setName("Far away heading"))
                .click(Locator.ClickOptions().setForce(true))

            // Assert
            assertThat(farAwayHeading).isInViewport()
        }
    }

    @Nested
    @VisitorLocale(languageTag = "ja-JP")
    inner class InJapanese {
        @Test
        fun `should show the translation kept in the site instead of fetching the README`(
            page: Page,
            externalServers: ExternalServers,
        ) {
            // Act
            page.navigate("/#/gallery/ComposePWA")

            // Assert
            assertThat(page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("目次"))).isVisible()
            assertEquals(
                expected = emptyList(),
                actual = externalServers.requestedUrls.filter { it.startsWith("https://raw.githubusercontent.com/") },
            )
        }

        @Test
        fun `should say that a work has no translation yet`(page: Page) {
            // Arrange
            page.route("**/files/readmes/ja/html2pdf.md") { route ->
                route.fulfill(Route.FulfillOptions().setStatus(404))
            }

            // Act
            page.navigate("/#/gallery/html2pdf")

            // Assert
            assertThat(page.getByText("このページでは、まだREADMEを表示できません。")).isVisible()
        }
    }

    private data class ImageSize(
        val description: String,
        val width: Double,
        val height: Double,
    )

    private fun assertImageSizes(
        page: Page,
        expectedSizes: List<ImageSize>,
    ) {
        for (expectedSize in expectedSizes) {
            val image = page.getByRole(AriaRole.IMG, Page.GetByRoleOptions().setName(expectedSize.description))
            assertThat(image).isVisible()
            val boundingBox = checkNotNull(image.boundingBox())
            assertEquals(
                expected = expectedSize,
                actual =
                    ImageSize(
                        description = expectedSize.description,
                        width = boundingBox.width,
                        height = boundingBox.height,
                    ),
            )
        }
    }
}
