plugins {
    id("tripsplit.kmp.library")
}

kotlin {
    sourceSets {
        commonTest.dependencies {
            implementation(projects.core.testing)
        }
    }
}
