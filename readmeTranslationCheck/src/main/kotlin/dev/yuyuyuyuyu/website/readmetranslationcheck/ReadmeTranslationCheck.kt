package dev.yuyuyuyuyu.website.readmetranslationcheck

import com.github.difflib.DiffUtils
import com.github.difflib.UnifiedDiffUtils
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.nameWithoutExtension
import kotlin.io.path.readText

private const val README_OWNER = "yuyuyuyuyu-dev"
private const val TRANSLATIONS_DIRECTORY = "shared/src/commonMain/composeResources/files/readmes/ja"
private const val TRANSLATION_SOURCES_FILE = "readme-translations.json"
private const val ISSUE_TITLE = "Japanese README translations are out of date"
private const val DIFF_CONTEXT_LINES = 3
private const val MINIMUM_CODE_FENCE_LENGTH = 3

fun checkReadmeTranslations(
    siteDirectory: Path,
    gitHub: GitHubConnection,
): String {
    val gitHubApi = GitHubApi(connection = gitHub)
    val outdatedTranslations = findOutdatedTranslations(siteDirectory = siteDirectory, gitHubApi = gitHubApi)
    val openIssue = gitHubApi.findOpenIssue(title = ISSUE_TITLE)

    if (outdatedTranslations.isEmpty()) {
        openIssue?.let { gitHubApi.closeIssue(issueNumber = it.number) }
        return "Every translation follows its English README."
    }

    val issueBody = describeOutdatedTranslations(outdatedTranslations = outdatedTranslations)
    if (openIssue == null) {
        gitHubApi.openIssue(title = ISSUE_TITLE, body = issueBody)
    } else {
        gitHubApi.updateIssueBody(issueNumber = openIssue.number, body = issueBody)
    }
    return "Outdated: ${outdatedTranslations.joinToString { it.name }}"
}

private class OutdatedTranslation(
    val name: String,
    val currentReadmeBlob: String,
    val readmeChanges: String,
)

@Serializable
private class TranslationSource(
    val translatedFrom: String? = null,
)

private fun findOutdatedTranslations(
    siteDirectory: Path,
    gitHubApi: GitHubApi,
): List<OutdatedTranslation> {
    val translationSources =
        Json.decodeFromString<Map<String, TranslationSource>>(
            siteDirectory.resolve(TRANSLATION_SOURCES_FILE).readText(),
        )
    val translatedNames =
        siteDirectory
            .resolve(TRANSLATIONS_DIRECTORY)
            .listDirectoryEntries()
            .filter { it.extension == "md" }
            .map { it.nameWithoutExtension }
            .sorted()

    return translatedNames.mapNotNull { name ->
        val currentReadme = gitHubApi.fetchCurrentReadme(owner = README_OWNER, repository = name)
        val translatedFrom = translationSources[name]?.translatedFrom
        if (currentReadme.blob == translatedFrom) {
            return@mapNotNull null
        }
        val translatedReadmeText =
            translatedFrom?.let {
                gitHubApi.fetchReadmeBlobText(owner = README_OWNER, repository = name, blob = it)
            } ?: ""
        OutdatedTranslation(
            name = name,
            currentReadmeBlob = currentReadme.blob,
            readmeChanges = diffReadme(before = translatedReadmeText, after = currentReadme.text),
        )
    }
}

private fun diffReadme(
    before: String,
    after: String,
): String {
    val beforeLines = before.lines()
    return UnifiedDiffUtils
        .generateUnifiedDiff(
            "README.md",
            "README.md",
            beforeLines,
            DiffUtils.diff(beforeLines, after.lines()),
            DIFF_CONTEXT_LINES,
        ).joinToString(separator = "\n")
}

private fun describeOutdatedTranslations(outdatedTranslations: List<OutdatedTranslation>): String {
    val sections =
        outdatedTranslations.map { translation ->
            val longestBacktickRun =
                Regex("`+")
                    .findAll(translation.readmeChanges)
                    .maxOfOrNull { it.value.length } ?: 0
            val fence = "`".repeat(maxOf(MINIMUM_CODE_FENCE_LENGTH, longestBacktickRun + 1))
            listOf(
                "## ${translation.name}",
                "",
                "- Translation: `$TRANSLATIONS_DIRECTORY/${translation.name}.md`",
                "- `translatedFrom` once it follows again: `${translation.currentReadmeBlob}`",
                "",
                "${fence}diff",
                translation.readmeChanges.trimEnd(),
                fence,
            ).joinToString(separator = "\n")
        }
    return listOf(
        "The English READMEs below have changed since their Japanese translations were made.",
        "Once a translation follows its English README again, " +
            "set its `translatedFrom` in `$TRANSLATION_SOURCES_FILE` to the value shown here.",
    ).plus(sections)
        .joinToString(separator = "\n\n")
}
