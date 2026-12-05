# Scores

All scores are functions of `Fuzz`, the counterpart of `rapidfuzz.fuzz`. They return a value from 0.0
(nothing in common) to 100.0 (match). Results in comments are shortened to two decimals.

## Overview

| Function | Use it when |
|---|---|
| `ratio` | Both strings should match as a whole |
| `partialRatio` | The shorter string may be only a part of the longer one |
| `tokenSortRatio`, `partialTokenSortRatio` | The word order does not matter |
| `tokenSetRatio`, `partialTokenSetRatio` | Repeated or additional words should weigh little |
| `tokenRatio`, `partialTokenRatio` | You want the better of the sort and the set comparison |
| `wRatio` | You do not know in advance which of the above fits |
| `qRatio` | Like `ratio`, but empty strings never match |

## Parameters

| Parameter | Default | Effect |
|---|---|---|
| `s1`, `s2` | | Strings to compare |
| `scoreCutoff` | `0.0` | Lower scores are returned as 0.0 |
| `processor` | `null` | Preparation applied to both strings |

## Processing

No score changes its input on its own. `Utils.defaultProcess` replaces everything but letters and
digits with spaces, trims and converts to lower case. Any `(String) -> String` works as processor.

```kotlin
Fuzz.ratio("Berlin", "berlin") // 83.33
Fuzz.ratio("Berlin", "berlin", processor = Utils::defaultProcess) // 100.0
Fuzz.ratio("kitten", "sitting", scoreCutoff = 70.0) // 0.0
```

## Simple ratio

Based on the number of insertions and deletions needed to turn one string into the other.

```kotlin
Fuzz.ratio("kitten", "sitting") // 61.54
```

## Partial ratio

Compares the shorter string with every window of the longer one, including windows at the edges.

```kotlin
Fuzz.ratio("river", "the river bank") // 52.63
Fuzz.partialRatio("river", "the river bank") // 100.0
```

## Token sort ratio

Sorts the words of both strings before comparing them.

```kotlin
Fuzz.ratio("green apple pie", "pie apple green") // 60.0
Fuzz.tokenSortRatio("green apple pie", "pie apple green") // 100.0
Fuzz.partialTokenSortRatio("apple pie", "pie green apple") // 80.0
```

## Token set ratio

Compares the shared words with the words unique to each side. The partial variant returns 100.0 as
soon as one word is shared.

```kotlin
Fuzz.tokenSetRatio("green apple", "apple apple green green") // 100.0
Fuzz.partialTokenSetRatio("green apple", "red apple") // 100.0
```

## Weighted ratio

`wRatio` returns the highest of several weighted scores. If one string is less than 1.5 times as long
as the other, it considers `tokenRatio`, scaled by 0.95. Otherwise it also considers `partialRatio`,
scaled by 0.9, or by 0.6 above a length factor of 8. It returns 0.0 if either string is empty.

```kotlin
Fuzz.wRatio("apple pie", "Pie, apple!") // 50.0
Fuzz.wRatio("apple pie", "Pie, apple!", processor = Utils::defaultProcess) // 95.0
Fuzz.qRatio("", "") // 0.0
```
