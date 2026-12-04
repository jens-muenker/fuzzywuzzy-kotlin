---
description: Core rules for Kotlin, Gradle and modules of fuzzywuzzy-kotlin
paths:
  - "**/*.{kt,kts}"
  - "**/AndroidManifest.xml"
  - "**/build.gradle*"
---

# Android core rules

**MUST** = merge blocker, **SHOULD** = justify deviations in the PR, **MUST NOT** = forbidden.

## Modules

- `:fuzzywuzzy_kotlin` is the published library (AAR via JitPack). It **MUST** stay free of Android APIs and runtime dependencies so it remains a pure JUnit test target. Change the public API only additively.
- `:app` is the Compose demo. It may use the library, never the other way round.

## Build

- Versions **MUST** live only in `gradle/libs.versions.toml`, never hard-coded in `build.gradle.kts`.
- Java 21; `compileSdk` and AGP follow Renovate. New dependencies **SHOULD** only be added with a justification.
- The library version comes from the `VERSION` environment variable (JitPack tag). Never set it by hand.
- After changing dependencies of `:app`, run `./gradlew :app:dependencies --write-locks` and commit `app/gradle.lockfile` (Trivy reads this file).

## Code

- Kotlin style: ktlint (`./gradlew ktlintFormat`). Configuration in `.editorconfig`.
- All text in the repository is English. KDoc explains why (`code-documentation-core.md`).
- **MUST NOT**: commented-out code, swallowed exceptions, magic numbers without a constant.
- **Coverage MUST** be at least 80 % (`./gradlew koverVerify`).
