plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kover)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.github.jensmuenker.fuzzywuzzy.sample"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.github.jensmuenker.fuzzywuzzy.sample"
        minSdk = 24
        targetSdk = 37
        versionCode = 3
        versionName = "4.0.0" // x-release-please-version
    }

    androidResources {
        // The demo only has English texts; without a filter every translation of its libraries is packaged.
        localeFilters += "en"
    }
    buildTypes {
        release {
            // Built in CI, so that a library change that breaks an optimized consumer build is noticed.
            optimization {
                enable = true
            }
        }
    }
    packaging {
        resources {
            // Read by kotlin-reflect, debuggers and IDE tooling only. License files stay.
            excludes += setOf("DebugProbesKt.bin", "kotlin/**", "kotlin-tooling-metadata.json", "META-INF/*.version")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(project(":fuzzywuzzy_kotlin"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
}

// Lockfile for Trivy: otherwise the repository has no resolved Gradle dependency list.
// Update with: ./gradlew :app:dependencies --write-locks
configurations.matching { it.name == "releaseRuntimeClasspath" }.configureEach {
    resolutionStrategy.activateDependencyLocking()
}
