# Migration

## Upgrading to 4.0.0

Version 4.0.0 replaces the implementation with a port of RapidFuzz and changes the license to MIT.
Scores can differ from earlier versions, so check thresholds in your code.

| Before | After |
|---|---|
| Packages `algorithms`, `ratios`, `diffutils`, `model` | Removed; all types are in `com.github.jensmuenker.fuzzywuzzy` |
| `ToStringFunction<String>` | `TextProcessor` |
| `ToStringFunction.NO_PROCESS` | `TextProcessor.NONE` |
| `DefaultStringFunction()` | `TextProcessor.DEFAULT` |
| `Applicable`, for example `SimpleRatio()` | `Scorer`, for example `Scorer.RATIO` |
| `ToStringFunction<T>` for custom objects | The `toText` argument |
| `BoundExtractedResult<T>` with `referent` and `string` | `ExtractedResult<T>` with `item` and `text` |
| `extractTop(query, choices, limit, cutoff)` | Same order; `cutoff` can be named |
| `extractOne` throws on an empty collection | `extractOne` returns `null` |

## Upgrading to 3.0.0

Version 3.0.0 renamed the package from `com.frosch2010.fuzzywuzzy_kotlin` to
`com.github.jensmuenker.fuzzywuzzy`.
