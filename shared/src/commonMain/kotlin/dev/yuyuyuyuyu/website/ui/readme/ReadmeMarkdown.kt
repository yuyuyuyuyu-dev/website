package dev.yuyuyuyuyu.website.ui.readme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.mikepenz.markdown.compose.components.MarkdownComponentModel
import com.mikepenz.markdown.compose.components.markdownComponents
import com.mikepenz.markdown.compose.elements.MarkdownHeader
import com.mikepenz.markdown.compose.elements.MarkdownParagraph
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.MarkdownTypography
import com.mikepenz.markdown.model.rememberMarkdownState
import dev.yuyuyuyuyu.website.data.GitHubRepository
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.findChildOfType
import org.intellij.markdown.ast.getTextInNode

@Composable
fun ReadmeMarkdown(
    markdown: String,
    repository: GitHubRepository,
    onScrollToHeading: (headingTop: Float) -> Unit,
) {
    val readmeState = rememberMarkdownState(content = markdown)
    val headingsByAnchor = remember(markdown) { mutableMapOf<String, LayoutCoordinates>() }
    val uriHandler = LocalUriHandler.current
    val readmeUriHandler =
        remember(repository, uriHandler, onScrollToHeading) {
            object : UriHandler {
                override fun openUri(uri: String) {
                    val heading =
                        headingsByAnchor[uri.removePrefix("#")]?.takeIf { coordinates ->
                            uri.startsWith("#") && coordinates.isAttached
                        }
                    if (heading == null) {
                        uriHandler.openUri(repository.resolveReadmeLink(link = uri))
                    } else {
                        onScrollToHeading(heading.positionInRoot().y)
                    }
                }
            }
        }
    val heading: @Composable (MarkdownComponentModel, TextStyle) -> Unit = { model, style ->
        ReadmeHeading(model = model, style = style, headingsByAnchor = headingsByAnchor)
    }

    CompositionLocalProvider(LocalUriHandler provides readmeUriHandler) {
        Markdown(
            markdownState = readmeState,
            modifier = Modifier.fillMaxWidth(),
            colors =
                markdownColor(
                    text = GruvboxLight.text,
                    codeBackground = GruvboxLight.surfaceSunken,
                    inlineCodeBackground = GruvboxLight.inlineCodeBackground,
                    dividerColor = GruvboxLight.border,
                ),
            typography = readmeTypography(),
            components =
                markdownComponents(
                    heading1 = { model -> heading(model, model.typography.h1) },
                    heading2 = { model -> heading(model, model.typography.h2) },
                    heading3 = { model -> heading(model, model.typography.h3) },
                    heading4 = { model -> heading(model, model.typography.h4) },
                    heading5 = { model -> heading(model, model.typography.h5) },
                    heading6 = { model -> heading(model, model.typography.h6) },
                    paragraph = { model ->
                        val images = imagesInReadmeParagraph(content = model.content, paragraph = model.node)
                        if (images == null) {
                            MarkdownParagraph(
                                content = model.content,
                                node = model.node,
                                style = model.typography.paragraph,
                            )
                        } else {
                            ReadmeImages(images = images, repository = repository)
                        }
                    },
                    table = { model -> ReadmeTable(model = model, repository = repository) },
                    custom = { elementType, model ->
                        if (elementType == MarkdownElementTypes.HTML_BLOCK) {
                            val images = imagesInReadmeHtmlBlock(content = model.content, htmlBlock = model.node)
                            ReadmeImages(images = images, repository = repository)
                        }
                    },
                ),
        )
    }
}

@Composable
private fun readmeTypography(): MarkdownTypography {
    val codeFontFamily = LocalCodeFontFamily.current
    val bodyText =
        MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 29.sp, color = GruvboxLight.text)
    val heading = bodyText.copy(fontWeight = FontWeight.Bold)
    return markdownTypography(
        h1 =
            TextStyle(
                fontFamily = codeFontFamily,
                fontSize = 32.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        h2 = heading.copy(fontSize = 24.sp, lineHeight = 34.sp),
        h3 = heading.copy(fontSize = 19.sp, lineHeight = 27.sp),
        h4 = heading,
        h5 = heading,
        h6 = heading,
        text = bodyText,
        paragraph = bodyText,
        ordered = bodyText,
        bullet = bodyText,
        list = bodyText,
        code =
            TextStyle(
                fontFamily = codeFontFamily,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                color = GruvboxLight.text,
            ),
        inlineCode = bodyText.copy(fontFamily = codeFontFamily, fontSize = 0.875.em),
        textLink = TextLinkStyles(style = SpanStyle(color = GruvboxLight.blue)),
    )
}

@Composable
private fun ReadmeHeading(
    model: MarkdownComponentModel,
    style: TextStyle,
    headingsByAnchor: MutableMap<String, LayoutCoordinates>,
) {
    val anchor =
        model.node
            .findChildOfType(MarkdownTokenTypes.ATX_CONTENT)
            ?.getTextInNode(model.content)
            ?.toString()
            ?.let(::headingAnchorOf)
    Box(
        modifier =
            Modifier.onGloballyPositioned { coordinates ->
                if (anchor != null) headingsByAnchor[anchor] = coordinates
            },
    ) {
        MarkdownHeader(content = model.content, node = model.node, style = style)
    }
}

private fun headingAnchorOf(headingText: String): String =
    headingText
        .trim()
        .lowercase()
        .filter { character -> character.isLetterOrDigit() || character == ' ' || character == '-' || character == '_' }
        .replace(oldChar = ' ', newChar = '-')
