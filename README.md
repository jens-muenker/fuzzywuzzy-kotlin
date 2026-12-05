# fuzzywuzzy-kotlin: fuzzy string matching for Android

[![JitPack version](https://jitpack.io/v/jens-muenker/fuzzywuzzy-kotlin.svg)](https://jitpack.io/#jens-muenker/fuzzywuzzy-kotlin)
[![JitPack downloads per month](https://jitpack.io/v/jens-muenker/fuzzywuzzy-kotlin/month.svg)](https://jitpack.io/#jens-muenker/fuzzywuzzy-kotlin)

fuzzywuzzy-kotlin scores how similar two strings are and finds the best matches in a collection. It
is a Kotlin port of the scoring functions of [RapidFuzz](https://github.com/rapidfuzz/RapidFuzz).

## Features

* Ratios for plain, partial, reordered and repeated words, plus a weighted combination.
* Search in collections of strings or of your own objects.
* No dependencies besides the Kotlin standard library.

## Requirements

* Android with `minSdk` 24 or higher.
* A build setup that can read Java 21 class files.

## Installation

The library is distributed through [JitPack](https://jitpack.io/#jens-muenker/fuzzywuzzy-kotlin).

With the Kotlin DSL, add the repository in `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Then add the dependency to your module's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.github.jens-muenker:fuzzywuzzy-kotlin:3.0.1") // x-release-please-version
}
```

With the Groovy DSL, add the repository in `settings.gradle`:

```groovy
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

Then add the dependency to your module's `build.gradle`:

```groovy
dependencies {
    implementation 'com.github.jens-muenker:fuzzywuzzy-kotlin:3.0.1' // x-release-please-version
}
```

## Usage

```kotlin
import com.github.jensmuenker.fuzzywuzzy.FuzzySearch
```

Compare two strings. Scores range from 0 to 100:

```kotlin
FuzzySearch.ratio("kitten", "sitting") // 62
FuzzySearch.weightedRatio("apple pie", "Pie, apple!") // 95
```

Find the best match in a list:

```kotlin
val cities = listOf("Berlin", "Bern", "Bergen", "Dublin", "Lisbon", "East Berlin")
FuzzySearch.extractOne("berlin", cities)?.item // Berlin
```

The package name differs from the dependency coordinates `com.github.jens-muenker:fuzzywuzzy-kotlin`,
because package names cannot contain hyphens.

## Documentation

| Document | Content |
|---|---|
| [Ratio methods](docs/algorithms.md) | How the scores differ and when to use which |
| [Searching collections](docs/extraction.md) | Best matches, cutoff, limit, custom objects, Java usage |
| [Migration](docs/migration.md) | Upgrading from earlier major versions |
| [Changelog](CHANGELOG.md) | Changes per release |
| [Contributing](CONTRIBUTING.md) | Branches, checks, pull requests and releases |

## Feedback and contributions

Ideas and bug reports are welcome as [issues](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues).

## Support this project

If this library is useful to you or your apps, consider supporting its development:

[!["Buy Me A Coffee"](https://www.buymeacoffee.com/assets/img/custom_images/orange_img.png)](https://buymeacoffee.com/jens.muenker)

## License

fuzzywuzzy-kotlin is licensed under the MIT License, see [LICENSE](LICENSE). [NOTICE](NOTICE) names
the ported work. Releases up to 3.0.1 are covered by the GNU General Public License, version 2.0 or
later.
