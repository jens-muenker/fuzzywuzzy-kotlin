# Migration

## Upgrading to 4.0.0

### Why the API changed

Releases up to 3.0.1 were translated from JavaWuzzy and therefore bound to the GNU General Public
License. Version 4.0.0 is a port of the MIT-licensed [RapidFuzz](https://github.com/rapidfuzz/RapidFuzz)
and changes the license to MIT. The API follows RapidFuzz instead of JavaWuzzy, so no earlier call
compiles unchanged. All types stay in the package `com.github.jensmuenker.fuzzywuzzy`, and the
dependency coordinates stay the same.

### Changes in behaviour

Check these even where the code compiles after renaming:

* **No processing by default.** Token ratios, the weighted ratio and the searches used to ignore case
  and punctuation. Now you have to pass `processor = Utils::defaultProcess` to get that.
* **Scores are `Double`.** Round with `roundToInt()` if you show or store integers, and check
  thresholds, because values can differ from earlier versions.
* **`extract` returns five results by default.** Pass `limit = null` for all.
* **No exceptions for empty input.** `extractOne` returns `null`, and a limit below 1 returns an empty
  list.

### Scores

`SimpleRatio()` and the other `Applicable` classes are replaced by function references.

| Up to 3.0.1 | 4.0.0 |
|---|---|
| `FuzzySearch.ratio(a, b)` | `Fuzz.ratio(a, b)` |
| `FuzzySearch.partialRatio(a, b)` | `Fuzz.partialRatio(a, b)` |
| `FuzzySearch.tokenSortRatio(a, b)` | `Fuzz.tokenSortRatio(a, b, processor = Utils::defaultProcess)` |
| `FuzzySearch.tokenSortPartialRatio(a, b)` | `Fuzz.partialTokenSortRatio(a, b, processor = Utils::defaultProcess)` |
| `FuzzySearch.tokenSetRatio(a, b)` | `Fuzz.tokenSetRatio(a, b, processor = Utils::defaultProcess)` |
| `FuzzySearch.tokenSetPartialRatio(a, b)` | `Fuzz.partialTokenSetRatio(a, b, processor = Utils::defaultProcess)` |
| `FuzzySearch.weightedRatio(a, b)` | `Fuzz.wRatio(a, b, processor = Utils::defaultProcess)` |

### Processing

| Up to 3.0.1 | 4.0.0 |
|---|---|
| `ToStringFunction<String>` | Any `(String) -> String` |
| `ToStringFunction.NO_PROCESS` | Omit the processor |
| `DefaultStringFunction()` | `Utils::defaultProcess` |

### Searching

| Up to 3.0.1 | 4.0.0 |
|---|---|
| `FuzzySearch.extractOne(query, choices)` | `Process.extractOne(query, choices, processor = process)` |
| `FuzzySearch.extractTop(query, choices, limit)` | `Process.extract(query, choices, processor = process, limit = limit)` |
| `FuzzySearch.extractSorted(query, choices)` | `Process.extract(query, choices, processor = process, limit = null)` |
| `FuzzySearch.extractAll(query, choices)` | `Process.extractIter(query, choices, processor = process).toList()` |
| `cutoff` argument | `scoreCutoff` |
| `Applicable` argument | `scorer`, for example `Fuzz::ratio` |
| `ToStringFunction<T>` for custom objects | `processor`, applied to a query of type `T` too |
| `ExtractedResult.string` or `BoundExtractedResult.referent` | `Match.choice` |
| `ExtractedResult.index` | `Match.key` |

Here `process` is `val process: (String) -> String = Utils::defaultProcess`.

### Example

Before:

```kotlin
val best = FuzzySearch.extractTop("berlin", cities, 3, 80)
val score: Int = FuzzySearch.weightedRatio("apple pie", "Pie, apple!")
```

After:

```kotlin
val best = Process.extract("berlin", cities, processor = Utils::defaultProcess, limit = 3, scoreCutoff = 80.0)
val score: Int = Fuzz.wRatio("apple pie", "Pie, apple!", processor = Utils::defaultProcess).roundToInt()
```

### Removed

The packages `algorithms`, `ratios`, `diffutils` and `model` are gone. From RapidFuzz,
`partial_ratio_alignment`, `cdist`, `cpdist` and the `distance` modules are not ported.

## Upgrading to 3.0.0

Version 3.0.0 renamed the package from `com.frosch2010.fuzzywuzzy_kotlin` to
`com.github.jensmuenker.fuzzywuzzy`.
