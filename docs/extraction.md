# Searching collections

`Process`, the counterpart of `rapidfuzz.process`, scores a query against every element of a
collection or map. Unless you pass another scorer, it uses [`wRatio`](algorithms.md#weighted-ratio).

The examples use this list. Results in comments are shortened to two decimals.

```kotlin
val cities = listOf("Berlin", "Bern", "Bergen", "Dublin", "Lisbon", "East Berlin")
val process: (String) -> String = Utils::defaultProcess
```

## Functions

| Function | Returns |
|---|---|
| `extractOne` | The first best match, or `null` if nothing reaches the cutoff |
| `extract` | The best matches, highest score first, at most `limit` (default 5) |
| `extractIter` | A lazy sequence of all matches in input order |

Each `Match` has the unprocessed `choice`, the `score` and the `key`: the position in a collection, or
the key in a map.

## Parameters

| Parameter | Default | Effect |
|---|---|---|
| `scorer` | `Fuzz::wRatio` | Rating of each pair |
| `processor` | no change | Preparation of the query and every choice |
| `limit` | `5` | Highest number of results of `extract`; `null` returns all |
| `scoreCutoff` | `0.0` | Matches with a lower score are dropped |

## Limit and cutoff

```kotlin
Process.extractOne("berlin", cities) // Match(choice=Berlin, score=83.33, key=0)
Process.extract("berlin", cities, processor = process).map { it.choice }
// [Berlin, East Berlin, Bern, Bergen, Dublin]
Process.extract("berlin", cities, processor = process, limit = 3, scoreCutoff = 85.0).map { it.choice }
// [Berlin, East Berlin]
Process.extract("berlin", cities, processor = process, limit = null).size // 6
Process.extractIter("berlin", cities, processor = process).map { it.score.toInt() }.toList()
// [100, 80, 66, 66, 50, 90]
```

## Choosing the scorer

Pass a function of `Fuzz`, or your own lambda. Its third argument is the lowest score that still
matters. It can rise during a search: `extractOne` raises it to the best score found so far, and
`extract` to the worst kept score once it holds `limit` matches.

```kotlin
Process.extractOne("berlin", cities, scorer = Fuzz::ratio, processor = process)?.choice // Berlin

val sameLength: Scorer = { query, choice, _ -> if (query.length == choice.length) 100.0 else 0.0 }
Process.extractOne("Oslo", cities, scorer = sameLength)?.choice // Bern
```

## Maps

```kotlin
val capitals = mapOf("de" to "Berlin", "ie" to "Dublin")
Process.extractOne("Berlin", capitals)?.key // de
```

## Custom objects

For other element types, the processor is required. It returns the string to compare, for the query as
well as for every choice.

```kotlin
data class City(val name: String, val country: String)

val places = listOf(City("Dublin", "Ireland"), City("Lisbon", "Portugal"))
val best = Process.extractOne(City("lisbon", "portugal"), places, processor = { "${it.name} ${it.country}".lowercase() })
best?.choice // City(name=Lisbon, country=Portugal)
best?.score // 100.0
```

## Usage from Java

All functions are static. Import `Process` explicitly: with a wildcard import its name is ambiguous
with `java.lang.Process`.

```java
import com.github.jensmuenker.fuzzywuzzy.Fuzz;
import com.github.jensmuenker.fuzzywuzzy.Match;
import com.github.jensmuenker.fuzzywuzzy.Process;

double score = Fuzz.ratio("kitten", "sitting");
Match<String, Integer> best = Process.extractOne("berlin", cities);
```
