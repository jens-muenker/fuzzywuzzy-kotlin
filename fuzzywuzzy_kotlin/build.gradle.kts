import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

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
        // Without this, consumers would have to compile against the SDK used here although no Android API is used.
        aarMetadata {
            minCompileSdk = 24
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

val libraryKotlin = libs.versions.kotlinLibrary.get()

kotlin {
    coreLibrariesVersion = libraryKotlin
    compilerOptions {
        // Language and API version are the release without its patch number.
        val release = KotlinVersion.fromVersion(libraryKotlin.substringBeforeLast('.'))
        languageVersion.set(release)
        apiVersion.set(release)
    }
}

/** Copies the license files into a resource directory, so that the AAR carries the terms it ships under. */
abstract class LicenseResourcesTask : DefaultTask() {
    @get:InputFiles
    abstract val licenseFiles: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun copyLicenseFiles() {
        // A project-specific folder avoids clashes with the META-INF/LICENSE files of other libraries.
        val target = outputDirectory.get().dir("META-INF/fuzzywuzzy-kotlin").asFile
        target.mkdirs()
        licenseFiles.forEach { it.copyTo(target.resolve(it.name), overwrite = true) }
    }
}

androidComponents {
    onVariants { variant ->
        val licenseResources =
            tasks.register<LicenseResourcesTask>("${variant.name}LicenseResources") {
                licenseFiles.from(rootProject.file("LICENSE"), rootProject.file("NOTICE"))
            }
        variant.sources.resources?.addGeneratedSourceDirectory(licenseResources, LicenseResourcesTask::outputDirectory)
    }
}

// The sources are distributed as well, so they need the license files too.
tasks.withType<Jar>().matching { it.name.startsWith("source") }.configureEach {
    into("META-INF/fuzzywuzzy-kotlin") {
        from(rootProject.file("LICENSE"), rootProject.file("NOTICE"))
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
                description.set("Fuzzy string matching for Android, ported from RapidFuzz.")
                url.set("https://github.com/jens-muenker/fuzzywuzzy-kotlin")
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/license/mit")
                    }
                }
            }

            afterEvaluate {
                from(components["release"])
            }
        }
    }
}
