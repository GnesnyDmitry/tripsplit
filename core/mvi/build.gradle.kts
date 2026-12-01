plugins {
    id("tripsplit.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.lifecycle.viewmodel)
        }
    }
}
