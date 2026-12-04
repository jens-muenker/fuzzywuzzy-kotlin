# AGENTS

## Modules

| Module | Content |
|--------|---------|
| `:fuzzywuzzy_kotlin` | Library (Android AAR via JitPack), without Android APIs or dependencies |
| `:app` | Compose demo (Material 3) |

## Commands

```bash
./gradlew ktlintCheck test koverVerify   # lint, unit tests, coverage gate (80 %)
./gradlew :app:assembleDebug             # build the demo app
./gradlew :app:dependencies --write-locks # update app/gradle.lockfile (for Trivy)
```

Prerequisites: JDK 21 and the Android SDK (`local.properties` with `sdk.dir`).

## Language

All text in this repository is English: code, comments, documentation, rules, skills, issues, commits and pull requests. No AI authorship notices.

## Branches and releases

Only `main` and `develop`. Feature branches go via pull request to `develop`, releases via pull request `develop` → `main`. release-please creates the tag and the release, JitPack builds the tag. Details: `git-flow` skill.

## Rules, agents, skills

- Rules: `.claude/rules/` (core, Compose, architecture, tests, review, documentation)
- Agents: `compose-builder`, `android-reviewer`, `android-verifier`, `documentation-reviewer`, `markdown-reviewer`
- Skills: `android-code-style`, `jetpack-compose-performance`, `material-3`, `migrate-xml-views-to-jetpack-compose`, `agp-9-upgrade`, `r8-analyzer`, `code-documentation`, `markdown-docs`, `git-flow`
