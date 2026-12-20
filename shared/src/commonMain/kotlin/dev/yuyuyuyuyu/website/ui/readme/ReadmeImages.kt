package dev.yuyuyuyuyu.website.ui.readme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.HtmlElementView
import dev.yuyuyuyuyu.website.data.GitHubRepository
import dev.yuyuyuyuyu.website.ui.components.opensUrl
import kotlinx.browser.document
import kotlinx.coroutines.suspendCancellableCoroutine
import org.w3c.dom.HTMLImageElement
import kotlin.coroutines.resume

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
    val naturalSize by produceState<IntSize?>(initialValue = null, source) {
        value = loadNaturalSize(source = source)
    }
    val loadedSize = naturalSize ?: return
    val displayedWidth = image.width ?: loadedSize.width
    val displayedHeight = image.height ?: (displayedWidth * loadedSize.height / loadedSize.width)
    val linkModifier =
        image.linkTarget?.let { linkTarget -> Modifier.opensUrl(url = repository.resolveReadmeLink(link = linkTarget)) }
            ?: Modifier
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
