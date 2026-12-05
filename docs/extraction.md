# Searching collections

The `extract` methods score a query against every element of a collection. Unless you pass another
algorithm, they use the [weighted ratio](algorithms.md#weighted-ratio).

The examples use this list:

```kotlin
val engines = listOf("google", "bing", "facebook", "linkedin", "twitter", "googleplus", "bingnews", "plexoogl")
```

## Methods

| Method | Returns |
|---|---|
| `extractOne` | The best match |
| `extractTop` | The best matches, highest score first, at most `limit` |
| `extractSorted` | All matches, highest score first |
| `extractAll` | All matches in the order of the collection |

Each result has the matched `string`, its `score` and its `index` in the collection.

## Best match

```kotlin
FuzzySearch.extractOne("goolge", engines) // (string: google, score: 83, index: 0)
```

`extractOne` throws `NoSuchElementException` if the collection is empty.

## Limit and cutoff

`limit` restricts the number of results. `cutoff` drops results with a score below it.

```kotlin
// limit 3
FuzzySearch.extractTop("goolge", engines, 3)
// [(string: google, score: 83, index: 0), (string: googleplus, score: 75, index: 5),
//  (string: plexoogl, score: 43, index: 7)]

// limit 3, cutoff 50
FuzzySearch.extractTop("goolge", engines, 3, 50)
// [(string: google, score: 83, index: 0), (string: googleplus, score: 75, index: 5)]
```

## All matches

For `extractSorted` and `extractAll`, a number as third argument is the cutoff, not a limit.

```kotlin
FuzzySearch.extractSorted("goolge", engines, 40)
// [(string: google, score: 83, index: 0), (string: googleplus, score: 75, index: 5),
//  (string: plexoogl, score: 43, index: 7)]

FuzzySearch.extractAll("goolge", engines)
// [(string: google, score: 83, index: 0), (string: bing, score: 22, index: 1),
//  (string: facebook, score: 29, index: 2), (string: linkedin, score: 29, index: 3),
//  (string: twitter, score: 15, index: 4), (string: googleplus, score: 75, index: 5),
//  (string: bingnews, score: 29, index: 6), (string: plexoogl, score: 43, index: 7)]
```

## Choosing the algorithm

Pass any `Applicable`, for example one of the ratio classes:

```kotlin
import com.github.jensmuenker.fuzzywuzzy.ratios.SimpleRatio

FuzzySearch.extractOne("goolge", engines, SimpleRatio()) // (string: google, score: 83, index: 0)
```

## Custom objects

For other element types, pass a `ToStringFunction<T>` that returns the text to compare. It is a
regular interface, so Kotlin needs an object expression instead of a lambda.

```kotlin
import com.github.jensmuenker.fuzzywuzzy.ToStringFunction

data class Team(val city: String, val name: String)

val byName = object : ToStringFunction<Team> {
    override fun apply(item: Team): String = "${item.city} ${item.name}"
}
val teams = listOf(Team("New York", "Jets"), Team("Dallas", "Cowboys"))

val match = FuzzySearch.extractOne("cowboys", teams, byName)
match.referent // Team(city=Dallas, name=Cowboys)
match.score // 90
```

## Usage from Java

The ratio methods are static, except `weightedRatio` with a string function. Call that one and the
`extract` methods through `FuzzySearch.INSTANCE`.

```java
int score = FuzzySearch.ratio("mysmilarstring", "mysimilarstring");
ExtractedResult best = FuzzySearch.INSTANCE.extractOne("cowboys", teams);
```
