package dev.yuyuyuyuyu.website.ui.top

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.yuyuyuyuyu.website.data.profileRepository
import dev.yuyuyuyuyu.website.language.LocalSiteLanguage
import dev.yuyuyuyuyu.website.language.SiteLanguage
import dev.yuyuyuyuyu.website.ui.components.PageColumn
import dev.yuyuyuyuyu.website.ui.components.SectionEyebrow
import dev.yuyuyuyuyu.website.ui.readme.RepositoryReadme

@Composable
fun SupportSection(onScrollToHeading: (headingTop: Float) -> Unit) {
    PageColumn(verticalPadding = PaddingValues(top = 64.dp, bottom = 72.dp), spacing = 8.dp) {
        SectionEyebrow(text = "// support")
        RepositoryReadme(
            repository = profileRepository,
            showsTranslation = LocalSiteLanguage.current == SiteLanguage.Japanese,
            onScrollToHeading = onScrollToHeading,
        )
    }
}
