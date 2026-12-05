# Changelog

## [4.0.0](https://github.com/jens-muenker/fuzzywuzzy-kotlin/compare/3.0.1...4.0.0) (2026-12-05)


### ⚠ BREAKING CHANGES

* The public API follows RapidFuzz (Fuzz, Process, Utils, Match), scores are Double and no score processes its input unless a processor is passed. The license changed from GPL-2.0-or-later to MIT. See docs/migration.md.

### Features

* replace the GPL-derived code with a RapidFuzz port under MIT ([#31](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues/31)) ([d377367](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/d3773674ad5d0d0e64a23e903e0ed0c27f08d9d8)), closes [#30](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues/30)

## [3.0.1](https://github.com/jens-muenker/fuzzywuzzy-kotlin/compare/3.0.0...3.0.1) (2026-12-05)


### Bug Fixes

* license the project under GPL-2.0-or-later ([1d06b42](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/1d06b42f408346ce2d2e858a6bfcbe2a10025d2b))
* license the project under GPL-2.0-or-later ([e0849d4](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/e0849d416440a2101bc8c36954a0ea06f826629b)), closes [#24](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues/24)

## [3.0.0](https://github.com/jens-muenker/fuzzywuzzy-kotlin/compare/2.0.0...3.0.0) (2026-12-05)


### ⚠ BREAKING CHANGES

* replace the import prefix com.frosch2010.fuzzywuzzy_kotlin with com.github.jensmuenker.fuzzywuzzy. The sample app gets a new applicationId.

### Features

* rename package to com.github.jensmuenker.fuzzywuzzy ([ee87492](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/ee8749281cf94f77b53b239a683f6d55cf0cb324))


### Bug Fixes

* **deps:** update dependency org.mockito:mockito-core to v5.25.0 ([#10](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues/10)) ([12902cc](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/12902cccbe929fc2513146dbf0cd342219e8d196))

## [2.0.0](https://github.com/jens-muenker/fuzzywuzzy-kotlin/compare/1.0.1...2.0.0) (2026-12-04)


### ⚠ BREAKING CHANGES

* modernize build, CI/CD and demo app ([#4](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues/4)) (#5)

### Features

* modernize build, CI/CD and demo app ([#4](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues/4)) ([#5](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues/5)) ([6ccdd97](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/6ccdd977d83ceee15353be66b7bbb96bdf2910c9))

## 1.0.1

* Refactored code.
* Updated dependencies and Gradle.

## 1.0.0

Based on [JavaWuzzy](https://github.com/xdrop/fuzzywuzzy) 1.4.0:

* Translated to Kotlin.
* Fixed a bug mentioned in [JavaWuzzy pull request 105](https://github.com/xdrop/fuzzywuzzy/pull/105).
