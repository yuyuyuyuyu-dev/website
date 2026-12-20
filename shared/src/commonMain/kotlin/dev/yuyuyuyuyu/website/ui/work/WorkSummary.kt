package dev.yuyuyuyuyu.website.ui.work

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.data.Work
import dev.yuyuyuyuyu.website.data.WorkCategory
import dev.yuyuyuyuyu.website.ui.components.TechChips
import dev.yuyuyuyuyu.website.ui.components.dashedTopBorder
import dev.yuyuyuyuyu.website.ui.components.opensUrl
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import website.shared.generated.resources.Res
import website.shared.generated.resources.detail_releases
import website.shared.generated.resources.detail_source_note
import website.shared.generated.resources.detail_tech_stack
import website.shared.generated.resources.ic_open_in_new

private data class SummaryLink(
    val label: String,
    val url: String,
)

@Composable
fun WorkSummary(
    work: Work,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(size = 10.dp)
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(color = GruvboxLight.surface, shape = shape)
                .border(width = 1.dp, color = GruvboxLight.border, shape = shape)
                .padding(all = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = (listOf(stringResource(work.category.label)) + work.platforms).joinToString(separator = " · "),
                fontFamily = LocalCodeFontFamily.current,
                fontSize = 12.sp,
                color = GruvboxLight.textMuted,
            )
            Text(
                text = work.name,
                fontFamily = LocalCodeFontFamily.current,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            summaryLinks(work = work).forEachIndexed { index, link ->
                SummaryLinkButton(link = link, isPrimary = index == 0)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(Res.string.detail_tech_stack),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = GruvboxLight.textSecondary,
            )
            TechChips(techs = work.techs)
        }
        SourceNote(work = work)
    }
}

@Composable
private fun summaryLinks(work: Work): List<SummaryLink> {
    val primaryLink =
        when {
            work.distribution != null -> {
                SummaryLink(label = work.distribution.label, url = work.distribution.url)
            }

            work.category == WorkCategory.App -> {
                SummaryLink(
                    label = stringResource(Res.string.detail_releases),
                    url = work.repository.releasesUrl,
                )
            }

            else -> {
                null
            }
        }
    return listOfNotNull(primaryLink, SummaryLink(label = "GitHub", url = work.repository.url))
}

@Composable
private fun SummaryLinkButton(
    link: SummaryLink,
    isPrimary: Boolean,
) {
    val shape = RoundedCornerShape(size = 8.dp)
    val contentColor = if (isPrimary) GruvboxLight.surface else GruvboxLight.text
    val surfaceModifier =
        if (isPrimary) {
            Modifier.background(color = GruvboxLight.blue)
        } else {
            Modifier.border(width = 1.dp, color = GruvboxLight.borderStrong, shape = shape)
        }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clip(shape)
                .then(surfaceModifier)
                .opensUrl(url = link.url)
                .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = link.label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = contentColor)
        Icon(
            painter = painterResource(Res.drawable.ic_open_in_new),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = contentColor,
        )
    }
}

@Composable
private fun SourceNote(work: Work) {
    val repositoryPath = "yuyuyuyuyu-dev/${work.name}"
    val note = stringResource(Res.string.detail_source_note, repositoryPath)
    val repositoryPathStart = note.indexOf(repositoryPath)
    Text(
        text =
            buildAnnotatedString {
                if (repositoryPathStart < 0) {
                    append(note)
                } else {
                    append(note.substring(startIndex = 0, endIndex = repositoryPathStart))
                    withStyle(SpanStyle(color = GruvboxLight.blue)) { append(repositoryPath) }
                    append(note.substring(startIndex = repositoryPathStart + repositoryPath.length))
                }
            },
        modifier =
            Modifier
                .dashedTopBorder(color = GruvboxLight.border)
                .padding(top = 16.dp)
                .opensUrl(url = work.repository.url),
        fontSize = 13.sp,
        lineHeight = 22.sp,
        color = GruvboxLight.textMuted,
    )
}
