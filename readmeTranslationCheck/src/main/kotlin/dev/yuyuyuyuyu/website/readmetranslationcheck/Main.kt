package dev.yuyuyuyuyu.website.readmetranslationcheck

import kotlin.io.path.Path

fun main() {
    val result =
        checkReadmeTranslations(
            siteDirectory = Path("."),
            gitHub =
                GitHubConnection(
                    apiUrl = System.getenv("GITHUB_API_URL") ?: "https://api.github.com",
                    repository = requireEnvironmentVariable(name = "GITHUB_REPOSITORY"),
                    token = requireEnvironmentVariable(name = "GITHUB_TOKEN"),
                ),
        )
    println(result)
}

private fun requireEnvironmentVariable(name: String): String {
    val value = System.getenv(name)
    check(!value.isNullOrEmpty()) { "$name is not set" }
    return value
}
