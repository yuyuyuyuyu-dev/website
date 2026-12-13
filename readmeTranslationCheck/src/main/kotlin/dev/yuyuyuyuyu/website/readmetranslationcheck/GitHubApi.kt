package dev.yuyuyuyuyu.website.readmetranslationcheck

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.net.HttpURLConnection
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.Base64

class GitHubConnection(
    val apiUrl: String,
    val repository: String,
    val token: String,
)

internal class GitHubApi(
    private val connection: GitHubConnection,
) {
    class Readme(
        val blob: String,
        val text: String,
    )

    @Serializable
    class Issue(
        val number: Int,
        val title: String,
        @SerialName("pull_request") val pullRequest: JsonElement? = null,
    )

    @Serializable
    private class FileContent(
        val sha: String,
        val content: String,
    )

    @Serializable
    private class BlobContent(
        val content: String,
    )

    private val httpClient = HttpClient.newHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    fun fetchCurrentReadme(
        owner: String,
        repository: String,
    ): Readme {
        val readme =
            json.decodeFromString<FileContent>(
                request(method = "GET", path = "/repos/$owner/$repository/contents/README.md"),
            )
        return Readme(blob = readme.sha, text = decodeBase64(content = readme.content))
    }

    fun fetchReadmeBlobText(
        owner: String,
        repository: String,
        blob: String,
    ): String {
        val blobContent =
            json.decodeFromString<BlobContent>(
                request(method = "GET", path = "/repos/$owner/$repository/git/blobs/$blob"),
            )
        return decodeBase64(content = blobContent.content)
    }

    fun findOpenIssue(title: String): Issue? =
        json
            .decodeFromString<List<Issue>>(
                request(method = "GET", path = "/repos/${connection.repository}/issues?state=open&per_page=100"),
            ).find { it.title == title && it.pullRequest == null }

    fun openIssue(
        title: String,
        body: String,
    ) {
        request(
            method = "POST",
            path = "/repos/${connection.repository}/issues",
            body =
                buildJsonObject {
                    put("title", title)
                    put("body", body)
                },
        )
    }

    fun updateIssueBody(
        issueNumber: Int,
        body: String,
    ) {
        request(
            method = "PATCH",
            path = "/repos/${connection.repository}/issues/$issueNumber",
            body = buildJsonObject { put("body", body) },
        )
    }

    fun closeIssue(issueNumber: Int) {
        request(
            method = "PATCH",
            path = "/repos/${connection.repository}/issues/$issueNumber",
            body =
                buildJsonObject {
                    put("state", "closed")
                    put("state_reason", "completed")
                },
        )
    }

    private fun request(
        method: String,
        path: String,
        body: JsonObject? = null,
    ): String {
        val request =
            HttpRequest
                .newBuilder(URI.create("${connection.apiUrl}$path"))
                .header("Accept", "application/vnd.github+json")
                .header("Authorization", "Bearer ${connection.token}")
                .header("Content-Type", "application/json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .method(
                    method,
                    body?.let { HttpRequest.BodyPublishers.ofString(it.toString()) }
                        ?: HttpRequest.BodyPublishers.noBody(),
                ).build()
        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
        check(response.statusCode() in HttpURLConnection.HTTP_OK until HttpURLConnection.HTTP_MULT_CHOICE) {
            "$method $path failed with ${response.statusCode()}: ${response.body()}"
        }
        return response.body()
    }

    private fun decodeBase64(content: String): String = Base64.getMimeDecoder().decode(content).toString(Charsets.UTF_8)
}
