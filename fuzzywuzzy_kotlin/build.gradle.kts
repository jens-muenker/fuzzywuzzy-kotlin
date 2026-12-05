plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kover)
    alias(libs.plugins.ktlint)
    id("maven-publish")
}

// JitPack sets VERSION from the Git tag; locally and in CI the SNAPSHOT fallback applies.
val libraryVersion: String = System.getenv("VERSION") ?: "0.0.0-SNAPSHOT"

android {
    namespace = "com.github.jensmuenker.fuzzywuzzy"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        minSdk = 24
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    testImplementation(libs.junit)
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.kotlin)
}

publishing {
    publications {
        register<MavenPublication>("release") {
            groupId = "com.github.jensmuenker"
            artifactId = "fuzzywuzzy_kotlin"
            version = libraryVersion

            pom {
                name.set("fuzzywuzzy-kotlin")
                description.set(
                    "fuzzywuzzy-kotlin is an Android library for string matching based on the JavaWuzzy Python algorithm. The algorithm uses Levenshtein distance to calculate similarity between strings.",
                )
                url.set("https://github.com/jens-muenker/fuzzywuzzy-kotlin")
                licenses {
                    license {
                        name.set("Apache License 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }
            }

            afterEvaluate {
                from(components["release"])
            }
        }
    }
}
