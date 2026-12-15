package dev.yuyuyuyuyu.website.nonspec

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import dev.yuyuyuyuyu.website.readmetranslationcheck.GitHubConnection
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.Base64
import java.util.concurrent.CopyOnWriteArrayList

const val SITE_REPOSITORY = "yuyuyuyuyu-dev/portfolio"

data class FakeReadme(
    val blob: String,
    val text: String,
)

data class FakeIssue(
    val number: Int,
    val title: String,
)

data class IssueWrite(
    val method: String,
    val path: String,
    val body: Map<String, String>,
)

class FakeGitHub(
    private val currentReadmes: Map<String, FakeReadme>,
    private val pastReadmes: Map<String, String>,
    private val openIssues: List<FakeIssue>,
) : AutoCloseable {
    val issueWrites: MutableList<IssueWrite> = CopyOnWriteArrayList()

    private val server =
        HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
            createContext("/") { exchange -> exchange.use { respond(exchange = it) } }
            start()
        }

    val connection =
        GitHubConnection(
            apiUrl = "http://127.0.0.1:${server.address.port}",
            repository = SITE_REPOSITORY,
            token = "fake-token",
        )

    override fun close() {
        server.stop(0)
    }

    private fun respond(exchange: HttpExchange) {
        val path = exchange.requestURI.path
        val currentReadmeName =
            Regex("^/repos/yuyuyuyuyu-dev/([^/]+)/contents/README\\.md$").find(path)?.groupValues?.get(1)
        val pastReadmeBlob =
            Regex("^/repos/yuyuyuyuyu-dev/[^/]+/git/blobs/([^/]+)$").find(path)?.groupValues?.get(1)

        when {
            exchange.requestMethod == "GET" && currentReadmeName != null -> {
                currentReadmes[currentReadmeName]?.let { readme ->
                    exchange.send(
                        body =
                            buildJsonObject {
                                put("sha", readme.blob)
                                put("content", encodeBase64(text = readme.text))
                            }.toString(),
                    )
                } ?: exchange.sendNotFound()
            }

            exchange.requestMethod == "GET" && pastReadmeBlob != null -> {
                pastReadmes[pastReadmeBlob]?.let { text ->
                    exchange.send(body = buildJsonObject { put("content", encodeBase64(text = text)) }.toString())
                } ?: exchange.sendNotFound()
            }

            exchange.requestMethod == "GET" && path == "/repos/$SITE_REPOSITORY/issues" -> {
                exchange.send(
                    body =
                        buildJsonArray {
                            openIssues.forEach { issue ->
                                add(
                                    buildJsonObject {
                                        put("number", issue.number)
                                        put("title", issue.title)
                                    },
                                )
                            }
                        }.toString(),
                )
            }

            path.startsWith("/repos/$SITE_REPOSITORY/issues") -> {
                issueWrites +=
                    IssueWrite(
                        method = exchange.requestMethod,
                        path = path,
                        body =
                            Json
                                .parseToJsonElement(exchange.requestBody.readAllBytes().toString(Charsets.UTF_8))
                                .jsonObject
                                .mapValues { it.value.jsonPrimitive.content },
                    )
                exchange.send(body = """{ "number": 1 }""")
            }

            else -> {
                exchange.sendNotFound()
            }
        }
    }

    private fun HttpExchange.send(body: String) {
        val bytes = body.toByteArray()
        sendResponseHeaders(HttpURLConnection.HTTP_OK, bytes.size.toLong())
        responseBody.write(bytes)
    }

    private fun HttpExchange.sendNotFound() {
        sendResponseHeaders(HttpURLConnection.HTTP_NOT_FOUND, -1)
    }

    private fun encodeBase64(text: String): String = Base64.getEncoder().encodeToString(text.toByteArray())
}
