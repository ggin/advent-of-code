package day

import common.DailyChallenge
import common.Input
import common.Matrix

class Day3 : DailyChallenge {
    override fun puzzle1(input: Input): Any {
        val matrix = input.toStringMatrix()
        return matrix.values()
            .filter { it.value == "#" }
            .sumOf { topLeft -> matrix.axisAlignedSquares(topLeft) }
    }

    private fun Matrix<String>.axisAlignedSquares(topLeft: Matrix.Value<String>): Long {
        return (1 until minOf(rowCount - topLeft.row, colCount - topLeft.col)).count { length ->
            at(topLeft.row, topLeft.col + length)!!.value == "#"
                    && at(topLeft.row + length, topLeft.col)!!.value == "#"
                    && at(topLeft.row + length, topLeft.col + length)!!.value == "#"
        }.toLong()
    }

    override fun puzzle2(input: Input): Any {
        val matrix = input.toStringMatrix()
        return matrix.values()
            .filter { it.value == "#" }
            .sumOf { topLeft -> matrix.axisAlignedSquares(topLeft) + matrix.tiltedSquares(topLeft) }
    }

    private fun Matrix<String>.tiltedSquares(topLeft: Matrix.Value<String>): Long {
        return (1 until minOf(rowCount - topLeft.row - 1, topLeft.col + 1)).sumOf { down ->
            (1 until minOf(rowCount - topLeft.row - down, colCount - topLeft.col)).count { across ->
                (at(topLeft.row + down, topLeft.col + across)!!.value == "#"
                        && at(topLeft.row + across, topLeft.col - down)!!.value == "#"
                        && at(topLeft.row + across + down, topLeft.col - down + across)!!.value == "#")
            }.toLong()
        }
    }
}