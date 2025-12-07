package day

import common.DailyChallenge
import common.Input
import common.toStringMatrix

typealias IntPair = Pair<Int, Int>

class Day7 : DailyChallenge {
    override fun puzzle1(input: Input): Long {
        val m = input.toStringMatrix()
        return 1L + (2..m.xCount).step(2).sumOf { x ->
            m.values().filter { it.x == x && it.value == "^" }.sumOf { splitter ->
                val beamStopper = (splitter.x - 2).downTo(0).step(2).firstOrNull { m.at(it, splitter.y)?.value == "^" }
                val beamSplitter = (splitter.x - 2).downTo(0).step(2).firstOrNull { m.at(it, splitter.y - 1)?.value == "^" || m.at(it, splitter.y + 1)?.value == "^" }
                if ((beamSplitter ?: 0) > (beamStopper ?: 0)) 1L else 0L
            }
        }
    }

    override fun puzzle2(input: Input): Long {
        val m = input.toStringMatrix()
                val childToParentList = mutableListOf<Pair<IntPair, IntPair>>()

                m.values().filter { it.value == "^" }.forEach { splitter ->
                    val leftChildX = (splitter.x + 1 .. m.xCount).first { m.at(it, splitter.y - 1)?.value != "." }
                    val rightChildX = (splitter.x + 1 .. m.xCount).first { m.at(it, splitter.y + 1)?.value != "." }
                    childToParentList += Pair(IntPair(leftChildX, splitter.y - 1), splitter.xy)
                    childToParentList += Pair(IntPair(rightChildX, splitter.y + 1), splitter.xy)
                }

                val ancestorsWeights = mutableMapOf<IntPair, Long>()
                ((m.xCount).downTo(2)).forEach { xIdx ->
                    childToParentList.filter { it.first.first == xIdx }.map { (child, parent) ->
                        val previousWeight = ancestorsWeights.getOrPut(parent) { 0L }
                        ancestorsWeights[parent] = previousWeight + ancestorsWeights.getOrDefault(child, 1)
                    }
                }

        return ancestorsWeights.filterKeys { p -> p.first == 2 }.values.first()
    }

}