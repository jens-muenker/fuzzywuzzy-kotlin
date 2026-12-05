# Ratio methods

All methods are on `FuzzySearch` and return a score from 0 (nothing in common) to 100 (match).

## Overview

| Method | Use it when | Preprocessing by default |
|---|---|---|
| `ratio` | Both strings should match as a whole | None |
| `partialRatio` | The shorter string may be only a part of the longer one | None |
| `tokenSortRatio`, `tokenSortPartialRatio` | The word order does not matter | Yes |
| `tokenSetRatio`, `tokenSetPartialRatio` | Repeated or additional words should weigh little | Yes |
| `weightedRatio` | You do not know in advance which of the above fits | Yes |

## Preprocessing

Preprocessing replaces non-word characters with spaces, converts to lower case and trims.
`ratio` and `partialRatio` compare the strings unchanged, so they are case-sensitive. Pass a string
function to preprocess them as well:

```kotlin
import com.github.jensmuenker.fuzzywuzzy.algorithms.DefaultStringFunction

FuzzySearch.ratio("New York", "new york") // 75
FuzzySearch.ratio("New York", "new york", DefaultStringFunction()) // 100
```

Every ratio method accepts such a `ToStringFunction<String>` as a third argument. To compare token or
weighted ratios without preprocessing, pass `ToStringFunction.NO_PROCESS`.

## Simple ratio

Compares both strings as a whole.

```kotlin
FuzzySearch.ratio("mysmilarstring", "myawfullysimilarstirng") // 72
FuzzySearch.ratio("mysmilarstring", "mysimilarstring") // 97
```

## Partial ratio

Compares the shorter string with matching sections of the longer one.

```kotlin
FuzzySearch.ratio("similar", "somewhresimlrbetweenthisstring") // 27
FuzzySearch.partialRatio("similar", "somewhresimlrbetweenthisstring") // 71
```

## Token sort ratio

Sorts the words of both strings before comparing them.

```kotlin
FuzzySearch.ratio("order words out of", "  words out of order") // 68
FuzzySearch.tokenSortRatio("order words out of", "  words out of order") // 100
FuzzySearch.tokenSortPartialRatio("order words out of", "  words out of order") // 100
```

## Token set ratio

Splits both strings into sets of words and compares the shared words with each full set. Repetitions
therefore do not lower the score.

```kotlin
FuzzySearch.tokenSetRatio("fuzzy was a bear", "fuzzy fuzzy fuzzy bear") // 100
FuzzySearch.tokenSetPartialRatio("fuzzy was a bear", "fuzzy fuzzy fuzzy bear") // 100
```

## Weighted ratio

Combines the simple ratio with the other methods and returns the highest weighted score. For strings
of similar length it considers the token ratios. If one string is at least 1.5 times as long as the
other, it considers the partial ratios and scales them down, more strongly above a factor of 8. It
returns 0 if either string is empty after preprocessing.

```kotlin
FuzzySearch.weightedRatio(
    "The quick brown fox jimps ofver the small lazy dog",
    "the quick brown fox jumps over the small lazy dog",
) // 97
```
