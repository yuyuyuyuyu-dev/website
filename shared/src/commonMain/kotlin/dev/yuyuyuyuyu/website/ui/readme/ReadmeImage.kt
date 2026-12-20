package dev.yuyuyuyuyu.website.ui.readme

import com.mikepenz.markdown.utils.resolveImageAlt
import com.mikepenz.markdown.utils.resolveImageLink
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.ast.findChildOfType
import org.intellij.markdown.ast.getTextInNode
import org.w3c.dom.HTMLElement
import org.w3c.dom.asList
import org.w3c.dom.parsing.DOMParser

data class ReadmeImage(
    val source: String,
    val description: String?,
    val width: Int?,
    val height: Int?,
    val linkTarget: String?,
)

private const val MARKDOWN_IMAGE_INDEX_ATTRIBUTE = "data-markdown-image-index"
private val separatorTokenTypes = setOf(MarkdownTokenTypes.EOL, MarkdownTokenTypes.WHITE_SPACE)
private val imageOnlyHtmlTagNames = setOf("a", "img", "br", "p", "picture", "source")

fun imagesInReadmeParagraph(
    content: String,
    paragraph: ASTNode,
): List<ReadmeImage>? {
    val children = paragraph.children.filterNot { child -> child.type in separatorTokenTypes }
    val markdownImages = children.map { child -> markdownImageOf(content = content, node = child) }
    val html =
        children
            .mapIndexed { index, child ->
                when {
                    child.type == MarkdownTokenTypes.HTML_TAG -> child.getTextInNode(content).toString()
                    markdownImages[index] != null -> """<img $MARKDOWN_IMAGE_INDEX_ATTRIBUTE="$index">"""
                    else -> return null
                }
            }.joinToString(separator = "")
    return parsedHtmlBody(html = html)
        ?.takeIf { body -> body.holdsOnlyImages() }
        ?.let { body -> imagesIn(body = body, markdownImages = markdownImages) }
        ?.ifEmpty { null }
}

fun imagesInReadmeHtmlBlock(
    content: String,
    htmlBlock: ASTNode,
): List<ReadmeImage> =
    parsedHtmlBody(html = htmlBlock.getTextInNode(content).toString())
        ?.let { body -> imagesIn(body = body, markdownImages = emptyList()) }
        .orEmpty()

@OptIn(ExperimentalWasmJsInterop::class)
private fun parsedHtmlBody(html: String): HTMLElement? {
    val document = DOMParser().parseFromString(str = html, type = "text/html".toJsString())
    return document.body
}

private fun HTMLElement.holdsOnlyImages(): Boolean =
    textContent.isNullOrBlank() &&
        getElementsByTagName("*").asList().all { element -> element.localName in imageOnlyHtmlTagNames }

private fun imagesIn(
    body: HTMLElement,
    markdownImages: List<ReadmeImage?>,
): List<ReadmeImage> =
    body.getElementsByTagName("img").asList().mapNotNull { image ->
        val enclosingLinkTarget = image.closest("a[href]")?.getAttribute("href")
        val markdownImage =
            image.getAttribute(MARKDOWN_IMAGE_INDEX_ATTRIBUTE)?.toIntOrNull()?.let { index -> markdownImages[index] }
        if (markdownImage != null) {
            markdownImage.copy(linkTarget = markdownImage.linkTarget ?: enclosingLinkTarget)
        } else {
            image.getAttribute("src")?.let { source ->
                ReadmeImage(
                    source = source,
                    description = image.getAttribute("alt"),
                    width = image.getAttribute("width")?.toIntOrNull(),
                    height = image.getAttribute("height")?.toIntOrNull(),
                    linkTarget = enclosingLinkTarget,
                )
            }
        }
    }

private fun markdownImageOf(
    content: String,
    node: ASTNode,
): ReadmeImage? =
    when (node.type) {
        MarkdownElementTypes.IMAGE -> {
            markdownImage(content = content, imageNode = node, linkTarget = null)
        }

        MarkdownElementTypes.INLINE_LINK -> {
            linkedImageNode(inlineLink = node)?.let { linkedImage ->
                val linkTarget =
                    node.findChildOfType(MarkdownElementTypes.LINK_DESTINATION)?.getTextInNode(content)?.toString()
                markdownImage(content = content, imageNode = linkedImage, linkTarget = linkTarget)
            }
        }

        else -> {
            null
        }
    }

private fun linkedImageNode(inlineLink: ASTNode): ASTNode? =
    inlineLink
        .findChildOfType(MarkdownElementTypes.LINK_TEXT)
        ?.children
        ?.filterNot { child -> child.type == MarkdownTokenTypes.LBRACKET || child.type == MarkdownTokenTypes.RBRACKET }
        ?.singleOrNull()
        ?.takeIf { child -> child.type == MarkdownElementTypes.IMAGE }

private fun markdownImage(
    content: String,
    imageNode: ASTNode,
    linkTarget: String?,
): ReadmeImage? {
    val source = imageNode.resolveImageLink(content = content, referenceLinkHandler = null) ?: return null
    return ReadmeImage(
        source = source,
        description = imageNode.resolveImageAlt(content = content),
        width = null,
        height = null,
        linkTarget = linkTarget,
    )
}
