package common

fun combineIntoPairs(r: IntRange) = combineIntoPairs(r, r)
fun combineIntoPairs(r1: IntRange, r2: IntRange) = r1.flatMap { x -> r2.map { Pair(x, it) } }

operator fun <T> Iterable<T>.times(other: Iterable<T>): Iterable<Iterable<T>> {
    val otherSeq = other.asSequence()
    return flatMap { a -> otherSeq.map { b -> listOf(a, b) } }
}

fun <T> cartesianProduct(iterables: Iterable<Iterable<T>>, reduce: (Iterable<T>) -> T): Iterable<T> =
    iterables.reduce { acc, i -> (acc * i).map { reduce(it) } }

// from https://gist.github.com/trygvea/a2d9cdbc19ceff3df7eb64ccef3c0597
fun <T> permute(list: List<T>): List<List<T>> = when {
    list.size > 10 -> throw Exception("You probably dont have enough memory to keep all those permutations")
    list.size <= 1 -> listOf(list)
    else ->
        permute(list.drop(1)).map { perm ->
            (list.indices).map { i ->
                perm.subList(0, i) + list.first() + perm.drop(i)
            }
        }.flatten()
}

fun <E> Iterable<E>.indexesOf(e: E) = mapIndexedNotNull { index, elem -> index.takeIf { elem == e } }

/** Every unordered pair of distinct positions (i < j). */
fun <T> List<T>.pairs(): List<Pair<T, T>> =
    indices.flatMap { i -> (i + 1..<size).map { j -> Pair(this[i], this[j]) } }

/** Every k-sized selection of distinct positions, in order of appearance. */
fun <T> List<T>.combinations(k: Int): List<List<T>> = when {
    k == 0 -> listOf(emptyList())
    k > size -> emptyList()
    else -> indices.flatMap { i -> drop(i + 1).combinations(k - 1).map { listOf(this[i]) + it } }
}

fun <T> List<List<T>>.transpose(): List<List<T>> =
    if (isEmpty()) emptyList() else first().indices.map { i -> map { it[i] } }

/** Merges overlapping or touching ranges into the smallest set of disjoint ranges, sorted by start. */
fun List<LongRange>.mergeOverlapping(): List<LongRange> =
    sortedBy { it.first }.fold(mutableListOf<LongRange>()) { acc, r ->
        val last = acc.lastOrNull()
        if (last != null && r.first <= last.last + 1) acc[acc.lastIndex] = last.first..maxOf(last.last, r.last)
        else acc.add(r)
        acc
    }

fun Iterable<Long>.product() = fold(1L) { acc, v -> acc * v }
