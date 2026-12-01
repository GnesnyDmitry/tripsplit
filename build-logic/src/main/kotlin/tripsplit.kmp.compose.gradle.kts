import com.android.build.api.dsl.androidLibrary

plugins {
    id("tripsplit.kmp.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    androidLibrary {
        // Required for Compose Multiplatform resources (strings, fonts) to be packaged into the APK.
        androidResources.enable = true
    }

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
