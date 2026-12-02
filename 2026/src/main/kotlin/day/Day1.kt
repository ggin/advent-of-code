package day

import common.DailyChallenge
import common.Input

class Day1 : DailyChallenge {
    override fun puzzle1(input: Input)  = input.toLong()
        .sortedByCount()
        .reversed()
        .take(3)
        .fold(1L) { acc, i -> acc * i }

    override fun puzzle2(input: Input) = input.toLong()
        .sortedByCount()
        .take(3)
        .fold(1L) { acc, i -> acc * i }

    private fun List<Long>.sortedByCount() = this.distinct()
        .associateWith { l -> this.count { it == l } }.toList()
        .sortedBy { (_, value) -> value }
        .map { it.first }
}
