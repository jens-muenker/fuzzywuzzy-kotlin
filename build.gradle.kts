plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kover)
    alias(libs.plugins.ktlint) apply false
}

dependencies {
    kover(project(":fuzzywuzzy_kotlin"))
    kover(project(":app"))
}

// Combined coverage (library + app) must be at least 80 %.
kover {
    reports {
        verify {
            rule {
                minBound(80)
            }
        }
    }
}
