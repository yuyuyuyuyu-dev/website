package dev.yuyuyuyuyu.website.data

import website.shared.generated.resources.Res
import website.shared.generated.resources.about_assert_no_unexpected_changes
import website.shared.generated.resources.about_compose_pwa
import website.shared.generated.resources.about_create_typography
import website.shared.generated.resources.about_html2pdf
import website.shared.generated.resources.about_input_source_handler
import website.shared.generated.resources.about_uncompressed_cd_ripper

val works =
    listOf(
        Work(
            name = "input-source-handler",
            category = WorkCategory.App,
            about = Res.string.about_input_source_handler,
            techs = listOf(Tech.Swift, Tech.SwiftUI),
            platforms = listOf("macOS"),
            distribution = null,
        ),
        Work(
            name = "uncompressed-cd-ripper",
            category = WorkCategory.App,
            about = Res.string.about_uncompressed_cd_ripper,
            techs = listOf(Tech.Tauri, Tech.TypeScript, Tech.React, Tech.Rust),
            platforms = listOf("macOS", "Windows", "Linux"),
            distribution = null,
        ),
        Work(
            name = "html2pdf",
            category = WorkCategory.CliTool,
            about = Res.string.about_html2pdf,
            techs = listOf(Tech.TypeScript, Tech.NodeJs),
            platforms = listOf("CLI"),
            distribution =
                DistributionLink(
                    label = "npm",
                    url = "https://www.npmjs.com/package/@yuyuyuyuyu-dev/html2pdf",
                ),
        ),
        Work(
            name = "CreateTypography",
            category = WorkCategory.Library,
            about = Res.string.about_create_typography,
            techs = listOf(Tech.Kotlin, Tech.JetpackCompose, Tech.ComposeMultiplatform),
            platforms = listOf("Android", "iOS", "Web"),
            distribution =
                DistributionLink(
                    label = "Maven Central",
                    url = "https://central.sonatype.com/artifact/dev.yuyuyuyuyu/createtypography",
                ),
        ),
        Work(
            name = "ComposePWA",
            category = WorkCategory.Plugin,
            about = Res.string.about_compose_pwa,
            techs = listOf(Tech.Kotlin, Tech.ComposeMultiplatform, Tech.Gradle),
            platforms = listOf("Gradle"),
            distribution =
                DistributionLink(
                    label = "Gradle Plugin Portal",
                    url = "https://plugins.gradle.org/plugin/dev.yuyuyuyuyu.composepwa",
                ),
        ),
        Work(
            name = "assert-no-unexpected-changes",
            category = WorkCategory.GitHubAction,
            about = Res.string.about_assert_no_unexpected_changes,
            techs = listOf(Tech.GitHubActions, Tech.Bash, Tech.Docker),
            platforms = listOf("GitHub Actions"),
            distribution = null,
        ),
    )
