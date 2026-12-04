---
name: git-flow
description: >-
  Branch, pull request and release flow of fuzzywuzzy-kotlin: only main and develop, releases via release-please and a JitPack tag.
  Use for creating a release, feature branch, pull request to develop or main, hotfix or back-merge.
disable-model-invocation: true
---

# git-flow

Binding guide for branches, pull requests and releases. There are only `main` and `develop`.

## Ground rules

- `main` is the released line. Every release tag points to a commit on `main`. `develop` is the integration line.
- Work happens on short-lived branches (`feature/*`, `bugfix/*`, `chore/*`) with a pull request to `develop`. No direct pushes to `main` or `develop`.
- Release: pull request `develop` → `main`. release-please then opens a release pull request. Merging it creates the tag and the GitHub release, and JitPack builds the tag. Nothing is published manually.
- Hotfix: branch off `main`, pull request to `main`. The `back-merge.yml` workflow then opens a pull request `main` → `develop`.
- Never use `--admin`, never force-push `main` or `develop`, never create tags by hand.
- Every pull request must pass the checks `android / android`, `trivy-fs / trivy-fs` and `gitleaks / gitleaks`. If one fails, fix the cause; do not skip it. Coverage must be at least 80 %.
- Commits and pull request titles follow Conventional Commits 1.0.0 (`feat:`, `fix:`, `perf:`, `refactor:`, `test:`, `docs:`, `chore:`, `ci:`). A `!` or `BREAKING CHANGE:` bumps the major version.
- Issues, commits and pull requests are written in English, without AI authorship notices.

## Feature or bugfix

1. Branch off `develop`: `git switch -c feature/<short-name> origin/develop`.
2. Check locally: `./gradlew ktlintCheck test koverVerify`.
3. Open a pull request to `develop`, wait for CI (`gh pr checks <nr> --watch`), merge.

## Release

1. Make sure `develop` is green and contains all intended changes.
2. Open a pull request `develop` → `main`, wait for the release gate, merge (merge commit, no squash, so release-please keeps the commit types).
3. Review and merge the release pull request created by release-please. The tag appears and JitPack builds it at `https://jitpack.io/#jens-muenker/fuzzywuzzy-kotlin`.
4. The back-merge pull request `main` → `develop` is created automatically.

Merging to `main` and merging the release pull request have external effects: ask first unless the task names them explicitly.
