package dev.yuyuyuyuyu.website.ui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.data.Work
import dev.yuyuyuyuyu.website.ui.components.IconTextLink
import dev.yuyuyuyuyu.website.ui.components.TechChips
import dev.yuyuyuyuyu.website.ui.components.clickableWithHandCursor
import dev.yuyuyuyuyu.website.ui.components.dashedTopBorder
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily
import org.jetbrains.compose.resources.stringResource
import website.shared.generated.resources.Res
import website.shared.generated.resources.ic_arrow_forward
import website.shared.generated.resources.ic_open_in_new
import website.shared.generated.resources.read_readme

@Composable
fun WorkCard(
    work: Work,
    onOpenWork: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(size = 10.dp)
    Column(
        modifier =
            modifier
                .background(color = GruvboxLight.surface, shape = shape)
                .border(width = 1.dp, color = GruvboxLight.border, shape = shape)
                .padding(all = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        WorkLabels(work = work)
        Text(
            text = work.name,
            modifier = Modifier.semantics { heading() }.clickableWithHandCursor(onClick = onOpenWork),
            fontFamily = LocalCodeFontFamily.current,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = stringResource(work.about),
            fontSize = 14.sp,
            lineHeight = 24.sp,
            color = GruvboxLight.textSecondary,
        )
        TechChips(techs = work.techs, modifier = Modifier.padding(top = 4.dp))
        Spacer(modifier = Modifier.weight(weight = 1f))
        WorkCardActions(work = work, onOpenWork = onOpenWork)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkLabels(work: Work) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(work.category.label),
            modifier =
                Modifier
                    .background(color = GruvboxLight.text, shape = RoundedCornerShape(size = 4.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            fontFamily = LocalCodeFontFamily.current,
            fontSize = 12.sp,
            color = GruvboxLight.surface,
        )
        Text(
            text = work.platforms.joinToString(separator = " · "),
            fontFamily = LocalCodeFontFamily.current,
            fontSize = 12.sp,
            color = GruvboxLight.textMuted,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkCardActions(
    work: Work,
    onOpenWork: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    FlowRow(
        modifier =
            Modifier
                .fillMaxWidth()
                .dashedTopBorder(color = GruvboxLight.border)
                .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        IconTextLink(
            label = stringResource(Res.string.read_readme),
            icon = Res.drawable.ic_arrow_forward,
            onClick = onOpenWork,
        )
        IconTextLink(
            label = "GitHub",
            icon = Res.drawable.ic_open_in_new,
            onClick = { uriHandler.openUri(work.repository.url) },
            isEmphasized = false,
        )
    }
}
