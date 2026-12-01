plugins {
    // Puts build-logic (and the AGP/Kotlin/Compose plugins it bundles) on the root classloader,
    // so every module resolves the same plugin classes.
    id("tripsplit.detekt") apply false
}

subprojects {
    apply(plugin = "tripsplit.detekt")
}
