package dev.yuyuyuyuyu.website.nonspec

import dev.yuyuyuyuyu.website.readmetranslationcheck.checkReadmeTranslations
import java.nio.file.Path
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.createDirectories
import kotlin.io.path.createTempDirectory
import kotlin.io.path.deleteRecursively
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

private const val ISSUE_TITLE = "Japanese README translations are out of date"
private const val TRANSLATIONS_DIRECTORY = "shared/src/commonMain/composeResources/files/readmes/ja"

class ReadmeTranslationCheckTest {
    private val sites = mutableListOf<Path>()

    @OptIn(ExperimentalPathApi::class)
    @AfterTest
    fun deleteSites() {
        sites.forEach { it.deleteRecursively() }
    }

    @Test
    fun `should open an issue with the changes of each English README that changed since its translation`() {
        // Arrange
        FakeGitHub(
            currentReadmes =
                mapOf(
                    "ComposePWA" to
                        FakeReadme(
                            blob = "new-pwa",
                            text =
                                """
                                # ComposePWA

                                New line
                                """.trimIndent(),
                        ),
                    "html2pdf" to FakeReadme(blob = "same-html2pdf", text = "# html2pdf\n"),
                ),
            pastReadmes =
                mapOf(
                    "old-pwa" to
                        """
                        # ComposePWA

                        Old line
                        """.trimIndent(),
                ),
            openIssues = emptyList(),
        ).use { fakeGitHub ->
            val site = createSite(translatedFrom = mapOf("ComposePWA" to "old-pwa", "html2pdf" to "same-html2pdf"))

            // Act
            checkReadmeTranslations(siteDirectory = site, gitHub = fakeGitHub.connection)

            // Assert
            assertEquals(expected = 1, actual = fakeGitHub.issueWrites.size)
            val issueWrite = fakeGitHub.issueWrites.single()
            assertEquals(expected = "POST", actual = issueWrite.method)
            assertEquals(expected = "/repos/$SITE_REPOSITORY/issues", actual = issueWrite.path)
            assertEquals(expected = ISSUE_TITLE, actual = issueWrite.body["title"])
            val issueBody = issueWrite.body.getValue("body")
            assertContains(charSequence = issueBody, regex = line("## ComposePWA"))
            assertContains(charSequence = issueBody, other = "`new-pwa`")
            assertContains(charSequence = issueBody, regex = line("-Old line"))
            assertContains(charSequence = issueBody, regex = line("+New line"))
            assertFalse(actual = line("## html2pdf").containsMatchIn(issueBody))
        }
    }

    @Test
    fun `should update the open issue instead of opening another`() {
        // Arrange
        FakeGitHub(
            currentReadmes =
                mapOf(
                    "ComposePWA" to
                        FakeReadme(
                            blob = "new-pwa",
                            text =
                                """
                                # ComposePWA

                                New line
                                """.trimIndent(),
                        ),
                ),
            pastReadmes =
                mapOf(
                    "old-pwa" to
                        """
                        # ComposePWA

                        Old line
                        """.trimIndent(),
                ),
            openIssues = listOf(FakeIssue(number = 7, title = ISSUE_TITLE)),
        ).use { fakeGitHub ->
            val site = createSite(translatedFrom = mapOf("ComposePWA" to "old-pwa"))

            // Act
            checkReadmeTranslations(siteDirectory = site, gitHub = fakeGitHub.connection)

            // Assert
            assertEquals(expected = 1, actual = fakeGitHub.issueWrites.size)
            val issueWrite = fakeGitHub.issueWrites.single()
            assertEquals(expected = "PATCH", actual = issueWrite.method)
            assertEquals(expected = "/repos/$SITE_REPOSITORY/issues/7", actual = issueWrite.path)
            assertContains(charSequence = issueWrite.body.getValue("body"), regex = line("+New line"))
        }
    }

    @Test
    fun `should show the whole English README when the translation has no record of its source`() {
        // Arrange
        FakeGitHub(
            currentReadmes = mapOf("ComposePWA" to FakeReadme(blob = "new-pwa", text = "# ComposePWA\n")),
            pastReadmes = emptyMap(),
            openIssues = emptyList(),
        ).use { fakeGitHub ->
            val site = createSite(translatedFrom = emptyMap())
            site.resolve("$TRANSLATIONS_DIRECTORY/ComposePWA.md").writeText("# ComposePWA\n")

            // Act
            checkReadmeTranslations(siteDirectory = site, gitHub = fakeGitHub.connection)

            // Assert
            assertEquals(expected = 1, actual = fakeGitHub.issueWrites.size)
            assertContains(
                charSequence =
                    fakeGitHub.issueWrites
                        .single()
                        .body
                        .getValue("body"),
                regex = line("+# ComposePWA"),
            )
        }
    }

    @Test
    fun `should keep a code fence in the changes from ending the diff block`() {
        // Arrange
        FakeGitHub(
            currentReadmes =
                mapOf(
                    "ComposePWA" to
                        FakeReadme(
                            blob = "new-pwa",
                            text =
                                """
                                ```shell
                                ./gradlew build
                                ```
                                """.trimIndent(),
                        ),
                ),
            pastReadmes =
                mapOf(
                    "old-pwa" to
                        """
                        ```shell
                        ./gradlew
                        ```
                        """.trimIndent(),
                ),
            openIssues = emptyList(),
        ).use { fakeGitHub ->
            val site = createSite(translatedFrom = mapOf("ComposePWA" to "old-pwa"))

            // Act
            checkReadmeTranslations(siteDirectory = site, gitHub = fakeGitHub.connection)

            // Assert
            val issueBody =
                fakeGitHub.issueWrites
                    .single()
                    .body
                    .getValue("body")
            assertContains(charSequence = issueBody, regex = line("````diff"))
            assertContains(charSequence = issueBody, regex = line("````"))
        }
    }

    @Test
    fun `should close the open issue once every translation follows its English README`() {
        // Arrange
        FakeGitHub(
            currentReadmes = mapOf("ComposePWA" to FakeReadme(blob = "new-pwa", text = "# ComposePWA\n")),
            pastReadmes = emptyMap(),
            openIssues = listOf(FakeIssue(number = 7, title = ISSUE_TITLE)),
        ).use { fakeGitHub ->
            val site = createSite(translatedFrom = mapOf("ComposePWA" to "new-pwa"))

            // Act
            checkReadmeTranslations(siteDirectory = site, gitHub = fakeGitHub.connection)

            // Assert
            assertEquals(
                expected =
                    listOf(
                        IssueWrite(
                            method = "PATCH",
                            path = "/repos/$SITE_REPOSITORY/issues/7",
                            body = mapOf("state" to "closed", "state_reason" to "completed"),
                        ),
                    ),
                actual = fakeGitHub.issueWrites,
            )
        }
    }

    @Test
    fun `should leave the issues alone when every translation follows its English README and no issue is open`() {
        // Arrange
        FakeGitHub(
            currentReadmes = mapOf("ComposePWA" to FakeReadme(blob = "new-pwa", text = "# ComposePWA\n")),
            pastReadmes = emptyMap(),
            openIssues = listOf(FakeIssue(number = 8, title = "Another issue")),
        ).use { fakeGitHub ->
            val site = createSite(translatedFrom = mapOf("ComposePWA" to "new-pwa"))

            // Act
            checkReadmeTranslations(siteDirectory = site, gitHub = fakeGitHub.connection)

            // Assert
            assertEquals(expected = emptyList(), actual = fakeGitHub.issueWrites)
        }
    }

    private fun createSite(translatedFrom: Map<String, String>): Path {
        val site = createTempDirectory(prefix = "site-").also { sites.add(it) }
        val translationsDirectory = site.resolve(TRANSLATIONS_DIRECTORY).createDirectories()
        translatedFrom.keys.forEach { name ->
            translationsDirectory.resolve("$name.md").writeText("# $name\n")
        }
        site.resolve("readme-translations.json").writeText(
            translatedFrom.entries.joinToString(prefix = "{", postfix = "}") { (name, blob) ->
                """"$name": { "translatedFrom": "$blob" }"""
            },
        )
        return site
    }

    private fun line(text: String): Regex = Regex(pattern = "^${Regex.escape(text)}$", option = RegexOption.MULTILINE)
}
