package day

import common.DailyChallenge
import common.Input
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class Day9 : DailyChallenge {
    override fun puzzle1(input: Input): Long {
        val pairs = input.values.map { s -> s.split(",").let { Pair(it[0].toLong(), it[1].toLong()) } }
        return pairs.maxOf { p1 ->
            pairs.filter { it != p1 }.maxOf { p2 -> abs(p1.first - p2.first + 1) * abs(p1.second - p2.second + 1) }
        }
    }

    override fun puzzle2(input: Input): Long {
        val redTiles = input.values.map { s -> s.split(",").let { Pair(it[0].toLong(), it[1].toLong()) } }.toSet()
        val areas = redTiles.flatMap { p1 -> redTiles
            .filter { p2 -> p1.first < p2.first && p1.second < p2.second }
            .map { p2 -> abs(p1.first - p2.first + 1) * abs(p1.second - p2.second + 1) } }
            .filter { it > 953812407L && it < 2396483216L}
            .distinct().sorted().reversed()
        println(areas)
        return 0L
    }

    fun puzzle2A(input: Input): Long {
        val redTiles = input.values.map { s -> s.split(",").let { Pair(it[0].toLong(), it[1].toLong()) } }.toSet()
        val outerTiles = redTiles.toMutableSet()

        val pairedRedTiles = redTiles.zip(redTiles.drop(1) + redTiles.first())
        pairedRedTiles.forEach { (p1, p2) ->
            if (p1.first == p2.first) (min(p1.second, p2.second) + 1).until(max(p1.second, p2.second)).forEach { outerTiles += Pair(p1.first, it) }
            if (p1.second == p2.second) (min(p1.first, p2.first) + 1).until(max(p1.first, p2.first)).forEach { outerTiles += Pair(it, p1.second) }
        }

        data class Candidate(val p1: Pair<Long, Long>, val p2: Pair<Long, Long>, val area: Long)

        val candidates =
            redTiles.flatMap { p1 -> redTiles.filter { it != p1 }.map { p2 -> Candidate(p1, p2, abs(p1.first - p2.first + 1) * abs(p1.second - p2.second + 1)) } }.sortedByDescending { it.area }

        val mostLeft = redTiles.minOf { it.first }
        val mostRight = redTiles.maxOf { it.first }
        val mostUp = redTiles.minOf { it.second }
        val mostDown = redTiles.maxOf { it.second }
        println("Most left: $mostLeft, up: $mostUp, down: $mostDown, right: $mostRight")
        val greenTiles = runBlocking {
            (mostLeft..mostRight).map { x ->
                async(Dispatchers.Default) {
                    if ((0..100).random() % 70 == 0) println("Processing x $x")
                    var canSkipNext = false
                    (mostUp..mostDown).filter { y ->
                        if (outerTiles.contains(Pair(x, y))) canSkipNext = false
                        if (canSkipNext) return@filter false
                        if (redTiles.contains(Pair(x, y))) {
                            canSkipNext = false
                            false
                        } else {
                            val hasLeftHorizontalLine = redTiles.any { o1 -> o1.second == y && redTiles.any { o2 -> o1.second == o2.second && o1.first < o2.first && o2.first < x } }
                            val hasRightHorizontalLine = redTiles.any { o1 -> o1.second == y && redTiles.any { o2 -> o1.second == o2.second && o1.first > o2.first && o2.first > x } }

                            val hasTopVerticalLine = redTiles.any { o1 -> o1.first == x && redTiles.any { o2 -> o1.first == o2.first && o1.second < o2.second && o2.second < y } }
                            val hasDownVerticalLine = redTiles.any { o1 -> o1.first == x && redTiles.any { o2 -> o1.first == o2.first && o1.second > o2.second && o2.second > y } }

                            val isGreen = ((hasLeftHorizontalLine || outerTiles.count { o -> o.second == y && o.first < x } % 2 == 1)
                                    && (hasRightHorizontalLine || outerTiles.count { o -> o.second == y && o.first > x } % 2 == 1)
                                    && (hasTopVerticalLine || outerTiles.count { o -> o.first == x && o.second < y } % 2 == 1)
                                    && (hasDownVerticalLine || outerTiles.count { o -> o.first == x && o.second > y } % 2 == 1))

                            if (!isGreen) canSkipNext = true
                            isGreen

                        }
                    }.map { Pair(x, it) }
                }
            }.awaitAll().flatten().toSet()
        }

        println("Green tiles built, size ${greenTiles.size}")

        val c = candidates.filter {
            println("Testing candidate: $it")
            (min(it.p1.first, it.p2.first)..max(it.p1.first, it.p2.first)).all { x ->
                (min(it.p1.second, it.p2.second)..max(it.p1.second, it.p2.second)).all { y ->
                    redTiles.contains(Pair(x, y)) || outerTiles.contains(Pair(x, y)) || greenTiles.contains(Pair(x, y))
                }
            }
        }
        println(c)

        /* (0..19L).forEach { y ->
             (0..12L).forEach { x ->
                 val p = Pair(x, y)
                 if (redTiles.contains(p)) print("#")
                 else if (outerTiles.contains(p)) print("X")
                 else if (greenTiles.contains(p)) print("O")
                 else print(".")
             }
             println()
         }*/
        return c.maxOf { it.area }
    }
}