# Changelog

## [4.1.0](https://github.com/jens-muenker/fuzzywuzzy-kotlin/compare/4.0.0...4.1.0) (2026-12-28)


### Features

* require only compileSdk 24 and ship a baseline profile ([99c2420](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/99c2420e3308a1e500d2775de96667cf5e36ff8d))
* require only compileSdk 24 and ship a baseline profile ([55edc01](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/55edc01f5a2ea07d94da32f1179a76a1b74f7118)), refs [#45](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues/45)


### Bug Fixes

* **deps:** update dependency androidx.activity:activity-compose to v1.13.1 ([#41](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues/41)) ([860090f](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/860090fcb7382aa02e1c6b2a4fa827e76b081735))
* **deps:** update dependency androidx.compose:compose-bom to v2026.12.00 ([#36](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues/36)) ([c34b259](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/c34b25990930b5642b8eaf41e24957e1d0b6d86c))
* **deps:** update dependency androidx.core:core-ktx to v1.20.0 ([#40](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues/40)) ([1816d19](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/1816d199651a1a13dc92bdd246d97dd5ab3dd9bf))
* status bar icons are unreadable in the demo app ([4918017](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/4918017fe410c88a86d58a91ad8a2d189e8dd2b5))
* status bar icons are unreadable in the demo app ([67773a6](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/67773a6f77eed66efb5a93a418ffeb8910ac7137)), refs [#47](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues/47)


### Performance Improvements

* apply the score cutoff inside wRatio ([f59444f](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/f59444f924bca1621b21d2d076ac7be88673380c))
* apply the score cutoff inside wRatio ([6d01a66](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/6d01a66eafdfe4ee867b5f139b6bb3f6f87cb6db)), refs [#44](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues/44)
* reduce allocations while scoring ([858569e](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/858569efd22b4918a5519be45d0d5cc7280eb6aa))
* reduce allocations while scoring ([f49634e](https://github.com/jens-muenker/fuzzywuzzy-kotlin/commit/f49634ec81a782825f3b606b1424f79095064e97)), refs [#43](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues/43)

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
