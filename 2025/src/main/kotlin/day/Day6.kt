package day

import common.DailyChallenge
import common.Input

class Day6 : DailyChallenge {
    override fun puzzle1(input: Input): Long {
        val lines = input.toStringList(" ").reversed()
        val ops = lines.first().map {
            when (it) {
                "+" -> Pair({ a: Long, b: Long -> a + b }, 0L)
                "*" -> Pair({ a: Long, b: Long -> a * b }, 1L)
                else -> throw RuntimeException("Unexpected op $it")
            }
        }
        return ops.mapIndexed { idx, op ->
            val operation = op.first
            val startValue = op.second
            lines.drop(1)
                .map { it[idx] }
                .fold(startValue) { acc, number -> operation.invoke(acc, number.toLong()) }
        }
            .sum()
    }

    override fun puzzle2(input: Input): Long {
        val lines = DailyChallenge::class.java.getResource(input.filepath)!!.readText().lines()
        var acc = 0L
        val localNumbers = mutableListOf<Long>()

        (lines.first().length-1).downTo(0).forEach { idx ->
            val a = lines.map { it[idx] }.joinToString("").trim()
            if (a.isBlank()) {
                localNumbers.clear()
            } else if (a.last() == '+') {
                localNumbers += a.dropLast(1).trim().toLong()
                acc += localNumbers.fold(0L) { acc, number -> acc + number }
            } else if (a.last() == '*') {
                localNumbers += a.dropLast(1).trim().toLong()
                acc += localNumbers.fold(1L) { acc, number -> acc * number }
            } else {
                localNumbers += a.trim().toLong()
            }
        }
        return acc
    }
}