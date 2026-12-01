plugins {
    id("tripsplit.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:domain"))
            implementation(project(":core:designsystem"))
            implementation(project(":core:mvi"))
            implementation(libs.library("lifecycle-viewmodel"))
            implementation(libs.library("lifecycle-viewmodel-compose"))
            implementation(libs.library("lifecycle-runtime-compose"))
            implementation(libs.library("koin-core"))
            implementation(libs.library("koin-core-viewmodel"))
            implementation(libs.library("koin-compose-viewmodel"))
            implementation(libs.library("kotlinx-datetime"))
        }
        commonTest.dependencies {
            implementation(project(":core:testing"))
        }
    }
}
