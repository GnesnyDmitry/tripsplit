plugins {
    id("tripsplit.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:domain"))
            api(libs.kotlinx.coroutines.test)
            api(libs.kotlin.test)
        }
        androidMain.dependencies {
            api(libs.kotlin.test.junit)
        }
    }
}
