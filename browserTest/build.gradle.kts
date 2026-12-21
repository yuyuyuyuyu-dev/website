plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
}

detekt {
    buildUponDefaultConfig = true
}

kotlin {
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

dependencies {
    testImplementation(libs.playwright)
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.serialization.json)
    testRuntimeOnly(libs.junit.platformLauncher)
}

val siteDirectory = rootProject.layout.projectDirectory.dir("webApp/build/dist/wasmJs/productionExecutable")

tasks.test {
    useJUnitPlatform()
    dependsOn(":webApp:wasmJsBrowserDistribution")
    inputs.dir(siteDirectory)
    systemProperty("siteDirectory", siteDirectory.asFile.path)
    environment("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")
}

ktlint {
    version =
        libs.versions.ktlint.cli
            .get()
}
