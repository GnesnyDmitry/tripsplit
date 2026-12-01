plugins {
    id("tripsplit.kmp.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.library("compose-runtime"))
            implementation(libs.library("compose-foundation"))
            implementation(libs.library("compose-ui"))
            implementation(libs.library("compose-material3"))
            implementation(libs.library("compose-material-icons-core"))
            implementation(libs.library("compose-components-resources"))
            implementation(libs.library("compose-ui-tooling-preview"))
        }
    }
}

compose.resources {
    packageOfResClass = "$derivedNamespace.resources"
}
