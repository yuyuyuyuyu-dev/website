package dev.yuyuyuyuyu.website.nonspec

import com.microsoft.playwright.Browser
import com.microsoft.playwright.BrowserContext
import com.microsoft.playwright.BrowserType
import com.microsoft.playwright.Page
import com.microsoft.playwright.Playwright
import com.microsoft.playwright.Route
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import org.junit.jupiter.api.extension.ExtensionContext
import org.junit.jupiter.api.extension.ParameterContext
import org.junit.jupiter.api.extension.ParameterResolver
import java.net.InetAddress
import java.net.InetSocketAddress
import java.nio.file.Path
import java.util.concurrent.Executors
import kotlin.io.path.extension
import kotlin.io.path.isRegularFile
import kotlin.io.path.readBytes

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class VisitorLocale(
    val languageTag: String,
)

class Site : ParameterResolver {
    override fun supportsParameter(
        parameterContext: ParameterContext,
        extensionContext: ExtensionContext,
    ): Boolean = parameterContext.parameter.type in setOf(Page::class.java, ExternalServers::class.java)

    override fun resolveParameter(
        parameterContext: ParameterContext,
        extensionContext: ExtensionContext,
    ): Any {
        val visit =
            extensionContext.getStore(NAMESPACE).computeIfAbsent(
                Visit::class.java,
                {
                    Visit(
                        siteBrowser =
                            extensionContext.root.getStore(NAMESPACE).computeIfAbsent(
                                SiteBrowser::class.java,
                                { SiteBrowser() },
                                SiteBrowser::class.java,
                            ),
                        languageTag = visitorLanguageTag(testClass = extensionContext.requiredTestClass),
                    )
                },
                Visit::class.java,
            )
        return when (parameterContext.parameter.type) {
            Page::class.java -> visit.page
            else -> visit.externalServers
        }
    }

    private fun visitorLanguageTag(testClass: Class<*>): String =
        generateSequence(testClass) { it.enclosingClass }
            .firstNotNullOfOrNull { it.getAnnotation(VisitorLocale::class.java) }
            ?.languageTag
            ?: "en-US"

    private companion object {
        val NAMESPACE: ExtensionContext.Namespace = ExtensionContext.Namespace.create(Site::class.java)
    }
}

class ExternalServers internal constructor(
    private val browserContext: BrowserContext,
    siteOrigin: String,
) {
    val requestedUrls = mutableListOf<String>()

    init {
        browserContext.route({ url -> !url.startsWith("$siteOrigin/") }) { route ->
            requestedUrls += route.request().url()
            route.fulfill(Route.FulfillOptions().setStatus(404))
        }
    }

    fun serveReadme(
        workName: String,
        readme: String,
    ) {
        browserContext.route(rawReadmeUrl(workName = workName)) { route ->
            requestedUrls += route.request().url()
            route.fulfill(
                Route
                    .FulfillOptions()
                    .setContentType("text/plain; charset=utf-8")
                    .setHeaders(mapOf("access-control-allow-origin" to "*"))
                    .setBody(readme),
            )
        }
    }

    fun failReadme(workName: String) {
        browserContext.route(rawReadmeUrl(workName = workName)) { route ->
            requestedUrls += route.request().url()
            route.fulfill(Route.FulfillOptions().setStatus(500))
        }
    }

    fun serveImage(
        url: String,
        width: Int,
        height: Int,
    ) {
        browserContext.route(url) { route -> route.fulfill(blankImage(width = width, height = height)) }
    }

    fun serveImage(
        urlPattern: Regex,
        width: Int,
        height: Int,
    ) {
        browserContext.route(urlPattern.toPattern()) { route ->
            route.fulfill(blankImage(width = width, height = height))
        }
    }

    private fun rawReadmeUrl(workName: String): String {
        val repository = "yuyuyuyuyu-dev/$workName"
        return "https://raw.githubusercontent.com/$repository/HEAD/README.md"
    }

    private fun blankImage(
        width: Int,
        height: Int,
    ) = Route
        .FulfillOptions()
        .setContentType("image/svg+xml")
        .setBody("""<svg xmlns="http://www.w3.org/2000/svg" width="$width" height="$height"></svg>""")
}

private class Visit(
    siteBrowser: SiteBrowser,
    languageTag: String,
) : AutoCloseable {
    private val browserContext =
        siteBrowser.browser.newContext(
            Browser
                .NewContextOptions()
                .setBaseURL(siteBrowser.siteOrigin)
                .setLocale(languageTag),
        )
    val externalServers = ExternalServers(browserContext = browserContext, siteOrigin = siteBrowser.siteOrigin)
    val page: Page = browserContext.newPage()

    override fun close() = browserContext.close()
}

private class SiteBrowser : AutoCloseable {
    private val siteServer = SiteServer(directory = Path.of(System.getProperty("siteDirectory")))
    private val playwright = Playwright.create()
    val browser: Browser = playwright.chromium().launch(BrowserType.LaunchOptions().setChannel("chrome"))
    val siteOrigin = siteServer.origin

    override fun close() {
        browser.close()
        playwright.close()
        siteServer.stop()
    }
}

private class SiteServer(
    private val directory: Path,
) {
    private val httpServer =
        HttpServer.create(InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0).apply {
            createContext("/") { exchange -> exchange.use { respond(exchange = it) } }
            executor = Executors.newVirtualThreadPerTaskExecutor()
            start()
        }
    val origin = "http://127.0.0.1:${httpServer.address.port}"

    fun stop() = httpServer.stop(0)

    private fun respond(exchange: HttpExchange) {
        val requestedPath =
            exchange.requestURI.path
                .removePrefix("/")
                .ifEmpty { "index.html" }
        val file = directory.resolve(requestedPath).normalize()
        if (!file.startsWith(directory) || !file.isRegularFile()) {
            exchange.sendResponseHeaders(404, -1)
            return
        }
        val body = file.readBytes()
        exchange.responseHeaders.add("content-type", CONTENT_TYPES[file.extension] ?: "application/octet-stream")
        exchange.responseHeaders.add("cache-control", "no-store")
        exchange.sendResponseHeaders(200, body.size.toLong())
        exchange.responseBody.write(body)
    }

    private companion object {
        val CONTENT_TYPES =
            mapOf(
                "html" to "text/html; charset=utf-8",
                "js" to "text/javascript; charset=utf-8",
                "mjs" to "text/javascript; charset=utf-8",
                "css" to "text/css; charset=utf-8",
                "json" to "application/json; charset=utf-8",
                "map" to "application/json; charset=utf-8",
                "wasm" to "application/wasm",
                "png" to "image/png",
                "ico" to "image/x-icon",
                "svg" to "image/svg+xml",
                "ttf" to "font/ttf",
                "md" to "text/markdown; charset=utf-8",
                "txt" to "text/plain; charset=utf-8",
                "xml" to "application/xml; charset=utf-8",
            )
    }
}
