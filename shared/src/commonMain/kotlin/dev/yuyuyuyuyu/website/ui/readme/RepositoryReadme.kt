package dev.yuyuyuyuyu.website.ui.readme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.data.GitHubRepository
import dev.yuyuyuyuyu.website.ui.components.IconTextLink
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import kotlinx.browser.window
import kotlinx.coroutines.await
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.MissingResourceException
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.w3c.fetch.Response
import website.shared.generated.resources.Res
import website.shared.generated.resources.detail_read_on_github
import website.shared.generated.resources.detail_readme_load_failed
import website.shared.generated.resources.detail_readme_unavailable
import website.shared.generated.resources.ic_open_in_new

private sealed interface ReadmeLoading {
    data object InProgress : ReadmeLoading

    data object NotTranslated : ReadmeLoading

    data object LoadFailed : ReadmeLoading

    data class Loaded(
        val markdown: String,
    ) : ReadmeLoading
}

@Composable
fun RepositoryReadme(
    repository: GitHubRepository,
    showsTranslation: Boolean,
    onScrollToHeading: (headingTop: Float) -> Unit,
) {
    val readme by produceState<ReadmeLoading>(initialValue = ReadmeLoading.InProgress, repository, showsTranslation) {
        value =
            if (showsTranslation) {
                loadBundledTranslation(repositoryName = repository.name)
            } else {
                fetchReadme(url = repository.readmeUrl)
            }
    }
    when (val loading = readme) {
        ReadmeLoading.InProgress -> {}

        ReadmeLoading.NotTranslated -> {
            ReadmeUnavailable(repository = repository, message = Res.string.detail_readme_unavailable)
        }

        ReadmeLoading.LoadFailed -> {
            ReadmeUnavailable(repository = repository, message = Res.string.detail_readme_load_failed)
        }

        is ReadmeLoading.Loaded -> {
            ReadmeMarkdown(
                markdown = loading.markdown,
                repository = repository,
                onScrollToHeading = onScrollToHeading,
            )
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
private suspend fun loadBundledTranslation(repositoryName: String): ReadmeLoading =
    try {
        ReadmeLoading.Loaded(markdown = Res.readBytes(path = "files/readmes/ja/$repositoryName.md").decodeToString())
    } catch (_: MissingResourceException) {
        ReadmeLoading.NotTranslated
    }

@OptIn(ExperimentalWasmJsInterop::class)
private suspend fun fetchReadme(url: String): ReadmeLoading {
    val markdown =
        runCatching {
            val response = window.fetch(input = url).await<Response>()
            if (response.ok) response.text().await<JsString>().toString() else null
        }.getOrNull()
    return markdown?.let { ReadmeLoading.Loaded(markdown = it) } ?: ReadmeLoading.LoadFailed
}

@Composable
private fun ReadmeUnavailable(
    repository: GitHubRepository,
    message: StringResource,
) {
    val uriHandler = LocalUriHandler.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(message),
            fontSize = 15.sp,
            color = GruvboxLight.textSecondary,
        )
        IconTextLink(
            label = stringResource(Res.string.detail_read_on_github),
            icon = Res.drawable.ic_open_in_new,
            onClick = { uriHandler.openUri("${repository.url}#readme") },
        )
    }
}
