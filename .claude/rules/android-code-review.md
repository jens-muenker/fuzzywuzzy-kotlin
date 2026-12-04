---
description: Review checklist for Kotlin and Compose changes
paths:
  - "**/*.kt"
---

# Code review

Check before merging:

1. The library stays free of Android APIs and runtime dependencies; public API changes are additive only.
2. Versions live only in the version catalog. Changes to `:app` dependencies come with an updated `app/gradle.lockfile`.
3. New logic has tests; `koverVerify` (80 %) and `ktlintCheck` pass.
4. Compose: state hoisting, `stringResource`, no calculations in the composable body, `@Preview` present.
5. KDoc is written in English and explains why.
6. Commit messages follow Conventional Commits; breaking changes are marked with `!`.
