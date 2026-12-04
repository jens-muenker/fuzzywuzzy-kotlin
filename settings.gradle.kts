// Why a mirror comes before Maven Central: Central rate-limits shared IP addresses such as those of
// hosted Renovate (HTTP 429), and Gradle then aborts the lockfile and wrapper updates.
pluginManagement {
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        // Ahead of mavenCentral(): Gradle stops at a throttled repository, so plugins that only
        // the portal hosts would otherwise never be reached.
        gradlePluginPortal()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        // Fallback for releases the mirror does not have yet.
        mavenCentral()
    }
}

rootProject.name = "fuzzywuzzy-kotlin"
include(":app")
include(":fuzzywuzzy_kotlin")
