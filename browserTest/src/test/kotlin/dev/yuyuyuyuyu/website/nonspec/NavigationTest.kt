package dev.yuyuyuyuyu.website.nonspec

import com.microsoft.playwright.Locator
import com.microsoft.playwright.Page
import com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat
import com.microsoft.playwright.options.AriaRole
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.util.regex.Pattern

@ExtendWith(Site::class)
@VisitorLocale(languageTag = "en-US")
class NavigationTest {
    @Test
    fun `should put the page in the URL and go back with the browser`(page: Page) {
        // Arrange
        page.navigate("/")
        page
            .getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("See what I made"))
            .click(Locator.ClickOptions().setForce(true))
        assertThat(page).hasURL(Pattern.compile("#/gallery$"))

        // Act
        page
            .getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Read the README"))
            .first()
            .click(Locator.ClickOptions().setForce(true))
        assertThat(page).hasURL(Pattern.compile("#/gallery/input-source-handler$"))
        page.goBack()

        // Assert
        assertThat(page).hasURL(Pattern.compile("#/gallery$"))
        assertThat(page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("Works"))).isVisible()
    }

    @Test
    fun `should open the gallery for a work that is not in it`(page: Page) {
        // Act
        page.navigate("/#/gallery/no-such-work")

        // Assert
        assertThat(page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("Works"))).isVisible()
    }

    @Test
    fun `should remember the language the visitor switched to`(page: Page) {
        // Arrange
        page.navigate("/")
        assertThat(page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("Yu Kobayashi"))).isVisible()

        // Act
        page
            .getByRole(AriaRole.TAB, Page.GetByRoleOptions().setName("日本語"))
            .click(Locator.ClickOptions().setForce(true))
        page.reload()

        // Assert
        assertThat(page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("小林 勇"))).isVisible()
        assertThat(page.locator("html")).hasAttribute("lang", "ja")
    }

    @Test
    fun `should list the fonts and the libraries with their licenses`(page: Page) {
        // Arrange
        page.navigate("/")
        val licensesLink = page.getByRole(AriaRole.BUTTON, Page.GetByRoleOptions().setName("Licenses"))
        assertThat(licensesLink).isAttached()
        page.mouse().wheel(0.0, 100_000.0)
        assertThat(licensesLink).isInViewport()

        // Act
        licensesLink.click(Locator.ClickOptions().setForce(true))

        // Assert
        assertThat(page).hasURL(Pattern.compile("#/licenses$"))
        assertThat(page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("M PLUS 1 Code"))).isVisible()
        assertThat(page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("Noto Sans JP"))).isVisible()
        assertThat(
            page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setName("AboutLibraries Core Library")),
        ).isAttached()
    }
}
