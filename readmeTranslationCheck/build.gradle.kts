plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
    application
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(file("../detekt.yml"))
    source.setFrom("src")
}

kotlin {
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.javaDiffUtils)
    testImplementation(libs.kotlin.test)
}

application {
    mainClass = "dev.yuyuyuyuyu.website.readmetranslationcheck.MainKt"
}

tasks.named<JavaExec>("run") {
    workingDir = rootDir
}

tasks.test {
    useJUnitPlatform()
}

ktlint {
    version =
        libs.versions.ktlint.cli
            .get()
}
