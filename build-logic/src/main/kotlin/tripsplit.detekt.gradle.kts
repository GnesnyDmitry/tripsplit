import io.gitlab.arturbosch.detekt.Detekt

plugins {
    id("io.gitlab.arturbosch.detekt")
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.files("config/detekt/detekt.yml"))
    // Scan every source set (commonMain, androidMain, iosMain, tests) instead of the JVM defaults.
    source.setFrom(files("src"))
    parallel = true
}

dependencies {
    "detektPlugins"(libs.library("detekt-formatting"))
    "detektPlugins"(libs.library("detekt-compose-rules"))
}

tasks.withType<Detekt>().configureEach {
    jvmTarget = "17"
    exclude("**/build/**")
    reports {
        html.required.set(true)
        xml.required.set(false)
        sarif.required.set(false)
        md.required.set(false)
        txt.required.set(false)
    }
}
