# Contributing

## License

Contributions are accepted under the MIT License. Start new Kotlin files with
`// SPDX-License-Identifier: MIT`. Do not take code or tests from GPL-licensed projects, including
JavaWuzzy, FuzzyWuzzy, python-Levenshtein and `rapidfuzz/Levenshtein`.

## Requirements

* JDK 21.
* Android SDK, with `sdk.dir` set in `local.properties`.

## Branches and pull requests

* `main` is the released line, `develop` the integration line.
* Branch off `develop` and open the pull request against `develop`.
* Commit messages and pull request titles follow [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/).
* All text in the repository is English.

## Checks

CI runs on GitHub-hosted runners and adds Trivy and gitleaks scans. Run the main checks locally:

```bash
./gradlew ktlintCheck test koverVerify
```

Test coverage must stay at 80 % or higher. Examples in the documentation are covered by
`DocumentationExamplesTest`; change both together.

After changing dependencies of `:app`, update the lockfile and commit it:

```bash
./gradlew :app:dependencies --write-locks
```

## Releases

Releases are automatic. A pull request from `develop` to `main`, merged with a merge commit, makes
release-please open a release pull request. Merging that creates the tag, and JitPack builds it.
Afterwards a back-merge pull request brings `main` into `develop`; merge it with a merge commit too.

## Sample app

The `:app` module is a demo built with Jetpack Compose and Material 3.

## Dependency updates

Renovate opens dependency pull requests against `develop`.
