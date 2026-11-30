package day

import common.DailyChallenge
import common.Input
import common.Matrix

class Day12 : DailyChallenge {

    data class Region(val x: Int, val y: Int, val indexes: List<Int>)

    override fun puzzle1(input: Input): Long {
        val lines = input.content.split("\n\n")
        val shapes = lines.dropLast(1).map { line ->
            val subLines = line.lines()
            val shape = Matrix(subLines.drop(1).map { it.split("") })
            shape
        }
        val regions = lines.last().lines().map { line ->
            val s = line.split(":")
            val x = s[0].substringBefore("x").toInt()
            val y = s[0].substringAfter("x").toInt()
            val indexes = s[1].trim().split(" ").map { it.toInt() }
            Region(x, y, indexes)
        }
        canFitAllShapes(shapes, regions.first())
        TODO()
    }

    fun canFitAllShapes(shapes: List<Matrix<String>>, region: Region): Boolean {
        val shapes = region.indexes.flatMapIndexed { idx, count -> (1..count).map { shapes[idx]} }
        val regionMatrix = Matrix((1..region.x).map { _ -> (1..region.y).map { _ -> "." } })
        return false
    }

    override fun puzzle2(input: Input): Long {
        TODO()
    }
}