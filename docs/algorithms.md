# Ratio methods

All methods are on `FuzzySearch` and return a score from 0 (nothing in common) to 100 (match). The
scores follow [RapidFuzz](https://github.com/rapidfuzz/RapidFuzz), rounded to integers.

## Overview

| Method | Use it when | Default processor |
|---|---|---|
| `ratio` | Both strings should match as a whole | `TextProcessor.NONE` |
| `partialRatio` | The shorter string may be only a part of the longer one | `TextProcessor.NONE` |
| `tokenSortRatio`, `tokenSortPartialRatio` | The word order does not matter | `TextProcessor.DEFAULT` |
| `tokenSetRatio`, `tokenSetPartialRatio` | Repeated or additional words should weigh little | `TextProcessor.DEFAULT` |
| `weightedRatio` | You do not know in advance which of the above fits | `TextProcessor.DEFAULT` |

## Processing

`TextProcessor.DEFAULT` replaces everything but letters and digits with spaces, trims and converts to
lower case. Every method accepts a processor as third argument; it is a functional interface, so a
lambda works too.

```kotlin
FuzzySearch.ratio("Berlin", "berlin") // 83
FuzzySearch.ratio("Berlin", "berlin", TextProcessor.DEFAULT) // 100
```

## Simple ratio

Based on the number of insertions and deletions needed to turn one string into the other.

```kotlin
FuzzySearch.ratio("kitten", "sitting") // 62
```

## Partial ratio

Compares the shorter string with every window of the longer one, including windows at the edges.

```kotlin
FuzzySearch.ratio("river", "the river bank") // 53
FuzzySearch.partialRatio("river", "the river bank") // 100
```

## Token sort ratio

Sorts the words of both strings before comparing them.

```kotlin
FuzzySearch.ratio("green apple pie", "pie apple green") // 60
FuzzySearch.tokenSortRatio("green apple pie", "pie apple green") // 100
FuzzySearch.tokenSortPartialRatio("apple pie", "pie green apple") // 80
```

## Token set ratio

Compares the shared words with the words unique to each side. The partial variant returns 100 as soon
as one word is shared.

```kotlin
FuzzySearch.tokenSetRatio("green apple", "apple apple green green") // 100
FuzzySearch.tokenSetPartialRatio("green apple", "red apple") // 100
```

## Weighted ratio

Returns the highest of several weighted scores. If one string is less than 1.5 times as long as the
other, it considers the token ratios, scaled by 0.95. Otherwise it also considers the partial ratios,
scaled by 0.9, or by 0.6 above a length factor of 8. It returns 0 if either string is empty.

```kotlin
FuzzySearch.weightedRatio("apple pie", "Pie, apple!") // 95
```
