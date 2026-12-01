plugins {
    id("tripsplit.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.lifecycle.viewmodel)
        }
    }
}
