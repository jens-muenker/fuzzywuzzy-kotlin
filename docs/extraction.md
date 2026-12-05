# Searching collections

The `extract` methods score a query against every element of a collection. Unless you pass another
scorer, they use the [weighted ratio](algorithms.md#weighted-ratio).

The examples use this list:

```kotlin
val cities = listOf("Berlin", "Bern", "Bergen", "Dublin", "Lisbon", "East Berlin")
```

## Methods

| Method | Returns |
|---|---|
| `extractOne` | The first best match, or `null` if nothing reaches the cutoff |
| `extractTop` | The best matches, highest score first, at most `limit` |
| `extractSorted` | All matches, highest score first |
| `extractAll` | All matches in the order of the collection |

Each `ExtractedResult` has the matched `item`, the compared `text`, the `score` and the `index` in the
collection.

## Limit and cutoff

`limit` restricts the number of results, `cutoff` drops results with a lower score.

```kotlin
FuzzySearch.extractOne("berlin", cities)?.item // Berlin
FuzzySearch.extractTop("berlin", cities, 3).map { it.score } // [100, 90, 80]
FuzzySearch.extractTop("berlin", cities, 3, cutoff = 85).map { it.item } // [Berlin, East Berlin]
FuzzySearch.extractSorted("berlin", cities, cutoff = 70).map { it.item } // [Berlin, East Berlin, Bern]
FuzzySearch.extractAll("berlin", cities).map { it.score } // [100, 80, 67, 67, 50, 90]
```

## Choosing the scorer

Pass one of the constants of `Scorer`, or your own lambda.

```kotlin
FuzzySearch.extractOne("berlin", cities, Scorer.RATIO)?.score // 83
```

## Custom objects

For other element types, pass `toText` to return the string to compare.

```kotlin
data class City(val name: String, val country: String)

val places = listOf(City("Dublin", "Ireland"), City("Lisbon", "Portugal"))
val best = FuzzySearch.extractOne("lisbon portugal", places, toText = { "${it.name} ${it.country}" })
best?.item // City(name=Lisbon, country=Portugal)
best?.score // 100
```

## Usage from Java

All methods are static.

```java
int score = FuzzySearch.ratio("kitten", "sitting");
ExtractedResult<String> best = FuzzySearch.extractOne("berlin", cities);
```
