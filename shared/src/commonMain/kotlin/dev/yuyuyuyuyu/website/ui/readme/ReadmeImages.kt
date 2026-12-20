package dev.yuyuyuyuyu.website.ui.readme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.HtmlElementView
import dev.yuyuyuyuyu.website.data.GitHubRepository
import dev.yuyuyuyuyu.website.ui.components.opensUrl
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import kotlinx.browser.document
import kotlinx.coroutines.suspendCancellableCoroutine
import org.w3c.dom.HTMLImageElement
import kotlin.coroutines.resume

private sealed interface ImageLoading {
    data object InProgress : ImageLoading

    data object Failed : ImageLoading

    data class Loaded(
        val naturalSize: IntSize,
    ) : ImageLoading
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadmeImages(
    images: List<ReadmeImage>,
    repository: GitHubRepository,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        images.forEach { image -> ReadmeImageView(image = image, repository = repository) }
    }
}

@Composable
private fun ReadmeImageView(
    image: ReadmeImage,
    repository: GitHubRepository,
) {
    val source = repository.resolveReadmeImage(source = image.source)
    val linkUrl = image.linkTarget?.let { linkTarget -> repository.resolveReadmeLink(link = linkTarget) }
    val imageLoading by produceState<ImageLoading>(initialValue = ImageLoading.InProgress, source) {
        value = loadNaturalSize(source = source)?.let(ImageLoading::Loaded) ?: ImageLoading.Failed
    }
    when (val loading = imageLoading) {
        ImageLoading.InProgress -> {}

        ImageLoading.Failed -> {
            ImageDescription(description = image.description.orEmpty(), linkUrl = linkUrl)
        }

        is ImageLoading.Loaded -> {
            LoadedImage(image = image, source = source, naturalSize = loading.naturalSize, linkUrl = linkUrl)
        }
    }
}

@Composable
private fun ImageDescription(
    description: String,
    linkUrl: String?,
) {
    val text =
        buildAnnotatedString {
            if (linkUrl == null) {
                append(description)
            } else {
                val linkStyles = TextLinkStyles(style = SpanStyle(color = GruvboxLight.blue))
                withLink(link = LinkAnnotation.Url(url = linkUrl, styles = linkStyles)) { append(description) }
            }
        }
    Text(text = text, fontSize = 16.sp, color = GruvboxLight.textSecondary)
}

@Composable
private fun LoadedImage(
    image: ReadmeImage,
    source: String,
    naturalSize: IntSize,
    linkUrl: String?,
) {
    val displayedWidth = image.width ?: naturalSize.width
    val displayedHeight = image.height ?: (displayedWidth * naturalSize.height / naturalSize.width)
    val linkModifier = linkUrl?.let { url -> Modifier.opensUrl(url = url) } ?: Modifier
    Box(
        modifier =
            Modifier
                .width(displayedWidth.dp)
                .aspectRatio(ratio = displayedWidth.toFloat() / displayedHeight)
                .then(linkModifier),
    ) {
        HtmlElementView(
            factory = { createImageElement(source = source, description = image.description) },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

private suspend fun loadNaturalSize(source: String): IntSize? =
    suspendCancellableCoroutine { continuation ->
        val probe = document.createElement("img") as HTMLImageElement
        probe.addEventListener(
            type = "load",
            callback = {
                val size = IntSize(width = probe.naturalWidth, height = probe.naturalHeight)
                continuation.resume(size.takeIf { size.width > 0 && size.height > 0 })
            },
        )
        probe.addEventListener(type = "error", callback = { continuation.resume(null) })
        probe.src = source
    }

private fun createImageElement(
    source: String,
    description: String?,
): HTMLImageElement {
    val image = document.createElement("img") as HTMLImageElement
    image.className = "readme-image"
    image.alt = description.orEmpty()
    image.src = source
    image.draggable = false
    image.style.setProperty("display", "block")
    image.style.setProperty("width", "100%")
    image.style.setProperty("height", "100%")
    return image
}
