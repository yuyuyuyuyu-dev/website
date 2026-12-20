package dev.yuyuyuyuyu.website.ui.top

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import dev.yuyuyuyuyu.website.data.Work
import dev.yuyuyuyuyu.website.language.SiteLanguage
import dev.yuyuyuyuyu.website.navigation.Route
import dev.yuyuyuyuyu.website.ui.components.SitePage
import dev.yuyuyuyuyu.website.ui.components.SiteSection
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import kotlinx.coroutines.launch

@Composable
fun TopScreen(
    works: List<Work>,
    onNavigate: (Route) -> Unit,
    onSelectLanguage: (SiteLanguage) -> Unit,
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var contactSectionOffset by remember { mutableFloatStateOf(0f) }

    SitePage(
        currentSection = SiteSection.Top,
        onNavigate = onNavigate,
        onSelectLanguage = onSelectLanguage,
        scrollState = scrollState,
    ) {
        HeroSection(
            onOpenGallery = { onNavigate(Route.Gallery) },
            onScrollToContact = {
                coroutineScope.launch { scrollState.animateScrollTo(value = contactSectionOffset.toInt()) }
            },
        )
        HorizontalDivider(color = GruvboxLight.border)
        TechStackSection(works = works)
        HorizontalDivider(color = GruvboxLight.border)
        Column(
            modifier =
                Modifier.onPlaced { coordinates ->
                    contactSectionOffset = coordinates.positionInRoot().y + scrollState.value
                },
        ) {
            ContactSection()
        }
        HorizontalDivider(color = GruvboxLight.border)
        SupportSection(
            onScrollToHeading = { headingTop ->
                coroutineScope.launch { scrollState.animateScrollTo(value = (scrollState.value + headingTop).toInt()) }
            },
        )
    }
}
