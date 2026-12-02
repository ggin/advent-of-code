package day

import common.DailyChallenge
import common.Input
import kotlin.text.forEach

class Day2 : DailyChallenge {
    val m = mapOf(
        Pair('r', 1),
        Pair('o', 2),
        Pair('y', 3),
        Pair('g', 4),
        Pair('b', 5),
        Pair('v', 6)
    )

    override fun puzzle1(input: Input) = input.singleValue.totalDistance()

    override fun puzzle2(input: Input) = input.singleValue.toCharArray().sortedByDescending { c -> if (c == 'r') 100 else m[c]!! }.joinToString("").totalDistance()

    private fun String.totalDistance(): Long {
        var distance = 0L
        var latest = 'r'
        this.forEach { c ->
            val indexOfLatest = m[latest]!!
            val indexOfCurrent = m[c]!!
            distance += indexOfCurrent.distance(indexOfLatest)
            latest = c
        }
        return distance
    }

    private fun Int.distance(other: Int) = if (this == other) m.size else (this - other).mod(m.size)
}
