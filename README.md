# fuzzywuzzy-kotlin: fuzzy string matching for Android

[![JitPack version](https://jitpack.io/v/jens-muenker/fuzzywuzzy-kotlin.svg)](https://jitpack.io/#jens-muenker/fuzzywuzzy-kotlin)
[![JitPack downloads per month](https://jitpack.io/v/jens-muenker/fuzzywuzzy-kotlin/month.svg)](https://jitpack.io/#jens-muenker/fuzzywuzzy-kotlin)

fuzzywuzzy-kotlin scores how similar two strings are, based on the
[Levenshtein distance](https://en.wikipedia.org/wiki/Levenshtein_distance), and finds the best
matches in a collection. It is a Kotlin fork of [JavaWuzzy](https://github.com/xdrop/fuzzywuzzy) by
[xdrop](https://github.com/xdrop), which is based on the Python library
[FuzzyWuzzy](https://github.com/seatgeek/fuzzywuzzy) by SeatGeek, now
[TheFuzz](https://github.com/seatgeek/thefuzz).

## Features

* Ratios for plain, partial, reordered and repeated words, plus a weighted combination.
* Search in collections of strings or of your own objects.
* No dependencies besides the Kotlin standard library.
* Includes a Kotlin implementation of [python-Levenshtein](https://github.com/ztane/python-Levenshtein/).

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
    implementation("com.github.jens-muenker:fuzzywuzzy-kotlin:3.0.0") // x-release-please-version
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
    implementation 'com.github.jens-muenker:fuzzywuzzy-kotlin:3.0.0' // x-release-please-version
}
```

## Upgrading to 3.0.0

Version 3.0.0 renames the package. Replace the prefix of your imports; subpackages keep their names.

| Before | After |
|---|---|
| `com.frosch2010.fuzzywuzzy_kotlin` | `com.github.jensmuenker.fuzzywuzzy` |

The dependency coordinates do not change. Releases up to 2.0.0 keep the old package.

## Usage

The package name `com.github.jensmuenker.fuzzywuzzy` differs from the dependency coordinates
`com.github.jens-muenker:fuzzywuzzy-kotlin`, because package names cannot contain hyphens. Import the
library like this:

```kotlin
import com.github.jensmuenker.fuzzywuzzy.FuzzySearch
```

Compare two strings. Scores range from 0 to 100:

```kotlin
FuzzySearch.ratio("mysmilarstring", "mysimilarstring") // 97
FuzzySearch.weightedRatio("New York", "new york") // 100
```

Find the best match in a list:

```kotlin
val teams = listOf("Atlanta Falcons", "New York Jets", "New York Giants", "Dallas Cowboys")
FuzzySearch.extractOne("cowboys", teams) // (string: Dallas Cowboys, score: 90, index: 3)
```

## Documentation

| Document | Content |
|---|---|
| [Ratio methods](docs/algorithms.md) | How the scores differ and when to use which |
| [Searching collections](docs/extraction.md) | Best matches, cutoff, limit, custom objects, Java usage |
| [Changelog](CHANGELOG.md) | Changes per release |
| [Contributing](CONTRIBUTING.md) | Branches, checks, pull requests and releases |

## Feedback and contributions

Ideas and bug reports are welcome as [issues](https://github.com/jens-muenker/fuzzywuzzy-kotlin/issues).

## Support this project

If this library is useful to you or your apps, consider supporting its development:

[!["Buy Me A Coffee"](https://www.buymeacoffee.com/assets/img/custom_images/orange_img.png)](https://buymeacoffee.com/jens.muenker)

## License

fuzzywuzzy-kotlin is licensed under the GNU General Public License, version 2.0 or any later version
(`GPL-2.0-or-later`), see [LICENSE](LICENSE). It is a translation of GPL-licensed projects; their
authors are named in [NOTICE](NOTICE).

* If you distribute an app that contains this library, the GPL applies to the app. In general you
  have to license it under the GPL and offer its complete source code.
* Libraries under Apache 2.0, such as AndroidX, can only be combined with it under GPL 3.0, which
  "or any later version" permits.
* Releases up to 3.0.0 stated Apache 2.0 by mistake.
