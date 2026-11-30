# common

Shared Kotlin utilities for Advent of Code. Extracted from the helpers that grew inside the 2023–2025 projects (the old years are untouched and keep their own copies).

Package: `common`. Coordinates: `me.guillaumeginer.aoc:common`.

## Using it from a year

Each year is its own Gradle build; consume `common` as a composite build:

```kotlin
// settings.gradle.kts
rootProject.name = "2026"
includeBuild("../common")

// build.gradle.kts
dependencies {
    implementation("me.guillaumeginer.aoc:common")
}
```

No publishing step: edits to `common` are picked up on the next build of the year. Run the library's own tests with `cd common && ./gradlew test`.

## Features

### `DailyChallenge`
Implement `puzzle1` and `puzzle2` (return `Any`: numbers or strings) in a class named `DayN`.
- `run()` loads `/dayN-input.txt` from resources, runs both puzzles and prints each answer with its timing.
- `getInput("test-input")` loads `/dayN-test-input.txt` (used by tests).
- The day number is derived from the class name.

### `Input`
Wraps the puzzle text (trailing whitespace trimmed).
- `content`, `values` (lines), `singleValue` (first line)
- `toInt()`, `toLong()` — one number per line
- `toIntList(sep)`, `toLongList(sep)`, `toStringList(sep)`, `toList(sep) { … }` — each line split on `sep` (default: characters), blanks dropped
- `toPairs(sep) { … }`, `toStringPairs(sep)` — two values per line
- `ints()`, `longs()` — every (negative-aware) number found on each line, ignoring other text
- `blocks()`, `split { … }` — groups of lines separated by blank lines
- `toStringMatrix()`, `toCharMatrix()`, `toIntMatrix()`, `toLongMatrix()`
- `Input("text")` for inline data; `Input.fromResource(path, clazz)` fails with the missing path in the message

### `Matrix<T>`
Immutable grid, coordinates are `(x = row, y = column)`.
- `at(x, y)` / `at(pair)` → `Value` (value + position) or `null` out of bounds; `contains`
- `values()`, `row(x)`, `column(y)`, `transpose()`, `map { … }`, `count { … }`
- `findFirst(v)`, `findAll(v)`
- `set(xy, v)` returns a copy (only the touched row is rebuilt)
- `neighbours(xy)` (orthogonal), `neighboursWithDiagonals(xy)`, `allValidDirections(value)`
- `Direction` (`UP/LEFT/DOWN/RIGHT`): `move`, `moveNTimes`, `opposite`, `turnLeft`, `turnRight`, `fromChar('^' | 'v' | '<' | '>')`

### Collections
- `combineIntoPairs(range[, range])`, `Iterable * Iterable`, `cartesianProduct`
- `permute(list)` (max 10 elements), `combinations(k)`, `pairs()` (unordered, i < j)
- `transpose()`, `indexesOf(e)`, `mergeOverlapping()` for `List<LongRange>`, `product()` for `Iterable<Long>`

### Math
`gcd`, `lcm` (also on `Iterable<Long>`), `modPow`, `manhattan`.

### Graph search
Generic over the node type; you supply the neighbour function.
- `bfs(start, isGoal, neighbours)` → fewest steps or `null`
- `dijkstra(start, isGoal, neighbours)` → cheapest cost or `null` (neighbours yield `node to cost`)
- `reachable(start, neighbours)` → set of reachable nodes
- `countPaths(from, to, neighbours)` → memoised path count in a DAG

## Differences from the per-year copies
- `puzzle1`/`puzzle2` return `Any`; the unused `puzzle2S` is gone.
- `Input` is built from text, with a clearer error for a missing input file.
- `Matrix.findFirst/findAll` no longer build nested lists; `set` validates bounds; `Direction.move` is now a method (`dx`/`dy` exposed) rather than a lambda property.
- Added: blocks, `ints()`, `transpose`, neighbours, direction turns, math, graph search, `combinations`/`pairs`.
