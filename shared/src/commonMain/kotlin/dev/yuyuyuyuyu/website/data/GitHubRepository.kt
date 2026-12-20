package dev.yuyuyuyuyu.website.data

data class GitHubRepository(
    val name: String,
) {
    val url: String = "https://github.com/yuyuyuyuyu-dev/$name"
    val releasesUrl: String = "$url/releases"
    val readmeUrl: String = "https://raw.githubusercontent.com/yuyuyuyuyu-dev/$name/HEAD/README.md"

    fun resolveReadmeLink(link: String): String =
        when {
            link.contains("://") || link.startsWith("mailto:") -> link
            link.startsWith("#") -> "$url$link"
            else -> "$url/blob/HEAD/${link.removePrefix("./")}"
        }

    fun resolveReadmeImage(source: String): String =
        when {
            source.contains("://") -> source
            else -> "https://raw.githubusercontent.com/yuyuyuyuyu-dev/$name/HEAD/${source.removePrefix("./")}"
        }
}

val profileRepository = GitHubRepository(name = "yuyuyuyuyu-dev")
