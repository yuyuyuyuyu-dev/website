package dev.yuyuyuyuyu.website.ui.readme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.mikepenz.markdown.compose.LocalMarkdownDimens
import com.mikepenz.markdown.compose.components.MarkdownComponentModel
import com.mikepenz.markdown.compose.elements.LocalTableRowIndex
import com.mikepenz.markdown.compose.elements.MarkdownTable
import com.mikepenz.markdown.compose.elements.MarkdownTableBasicText
import com.mikepenz.markdown.compose.elements.MarkdownTableHeader
import dev.yuyuyuyuyu.website.data.GitHubRepository
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMTokenTypes

@Composable
fun ReadmeTable(
    model: MarkdownComponentModel,
    repository: GitHubRepository,
) {
    MarkdownTable(
        content = model.content,
        node = model.node,
        style = model.typography.table,
        headerBlock = { content, header, tableWidth, style ->
            MarkdownTableHeader(
                content = content,
                header = header,
                tableWidth = tableWidth,
                style = style,
                maxLines = Int.MAX_VALUE,
            )
        },
        rowBlock = { content, row, tableWidth, style ->
            ReadmeTableRow(
                content = content,
                row = row,
                tableWidth = tableWidth,
                style = style,
                repository = repository,
            )
        },
    )
}

@Composable
private fun ReadmeTableRow(
    content: String,
    row: ASTNode,
    tableWidth: Dp,
    style: TextStyle,
    repository: GitHubRepository,
) {
    val rowIndex = LocalTableRowIndex.current
    Row(modifier = Modifier.widthIn(min = tableWidth), verticalAlignment = Alignment.CenterVertically) {
        row.children.filter { it.type == GFMTokenTypes.CELL }.forEachIndexed { columnIndex, cell ->
            Box(
                modifier =
                    Modifier
                        .padding(LocalMarkdownDimens.current.tableCellPadding)
                        .weight(weight = 1f)
                        .semantics {
                            collectionItemInfo =
                                CollectionItemInfo(
                                    rowIndex = rowIndex,
                                    rowSpan = 1,
                                    columnIndex = columnIndex,
                                    columnSpan = 1,
                                )
                        },
            ) {
                val images = imagesInReadmeParagraph(content = content, paragraph = cell)
                if (images == null) {
                    MarkdownTableBasicText(content = content, cell = cell, style = style, maxLines = Int.MAX_VALUE)
                } else {
                    ReadmeImages(images = images, repository = repository)
                }
            }
        }
    }
}
