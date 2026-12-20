package dev.yuyuyuyuyu.website.data

import org.jetbrains.compose.resources.StringResource
import website.shared.generated.resources.Res
import website.shared.generated.resources.category_app
import website.shared.generated.resources.category_cli_tool
import website.shared.generated.resources.category_github_action
import website.shared.generated.resources.category_library
import website.shared.generated.resources.category_plugin

enum class WorkCategory(
    val label: StringResource,
) {
    App(label = Res.string.category_app),
    CliTool(label = Res.string.category_cli_tool),
    Library(label = Res.string.category_library),
    Plugin(label = Res.string.category_plugin),
    GitHubAction(label = Res.string.category_github_action),
}

data class DistributionLink(
    val label: String,
    val url: String,
)

data class Work(
    val name: String,
    val category: WorkCategory,
    val about: StringResource,
    val techs: List<Tech>,
    val platforms: List<String>,
    val distribution: DistributionLink?,
) {
    val repository: GitHubRepository = GitHubRepository(name = name)
}
