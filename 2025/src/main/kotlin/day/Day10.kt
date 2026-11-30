package day

import common.DailyChallenge
import common.Input
import java.util.*

data class ButtonOperation(val buttons: List<Int>) {

    fun transformBitSet(bs: BitSet): BitSet {
        val newBs = BitSet(bs.size())
        buttons.forEach { idx -> newBs.set(idx, true) }
        val transformedBs = newBs.apply { this.xor(bs) }
        return transformedBs
    }

    fun transformList(l: List<Int>) = l.mapIndexed { idx, i -> if (buttons.contains(idx)) i+1 else i }
}

class Day10 : DailyChallenge {
    val regex1 = Regex("""\[([.#]+)] ([(\d,+) ]+) \{([\d,]+)}""")
    val regex2 = Regex("""([\d,]+)""")

    override fun puzzle1(input: Input): Long {
        return input.values
            .sumOf { line ->
                val matchResult = regex1.find(line)
                val desiredOutput = matchResult!!.groups[1]!!.value
                val buttonsString = regex2.findAll(matchResult.groups[2]!!.value).map { it.groupValues[1] }.toList()
                val buttonOperations = buttonsString
                    .map { s -> s.split(",").map { it.toInt() } }
                    .map { ButtonOperation(it) }
                fewestTotalPresses(desiredOutput, buttonOperations)
            }
    }

    private fun fewestTotalPresses(desiredOutput: String, buttonOps: List<ButtonOperation>): Long {
        val bs = BitSet(desiredOutput.length)
        val desiredBs = BitSet(desiredOutput.length)
        desiredOutput.forEachIndexed { idx, c -> desiredBs.set(idx, c == '#') }
        val cachedResults = mutableMapOf<BitSet, Long>()
        fewestTotalPressesRec(desiredBs, bs, 0L, buttonOps, cachedResults)
        return cachedResults[desiredBs]!!
    }


    private fun fewestTotalPressesRec(
        desiredOutput: BitSet,
        currentOutput: BitSet,
        buttonPressCount: Long,
        buttonOps: List<ButtonOperation>,
        cachedResults: MutableMap<BitSet, Long>
    ) {
        val fewestTotalSoFar = cachedResults[desiredOutput]
        if (fewestTotalSoFar != null && fewestTotalSoFar < buttonPressCount) return
        val cachedResult = cachedResults[currentOutput]
        if (cachedResult == null || buttonPressCount < cachedResult) {
            cachedResults[currentOutput] = buttonPressCount
            if (desiredOutput != currentOutput) {
                buttonOps.forEach { buttonOp ->
                    val newOutput = buttonOp.transformBitSet(currentOutput)
                    fewestTotalPressesRec(desiredOutput, newOutput, buttonPressCount + 1L, buttonOps, cachedResults)
                }
            }
        }
    }

    override fun puzzle2(input: Input): Long {
        return input.values
            .sumOf { line ->
                val matchResult = regex1.find(line)
                val buttonsString = regex2.findAll(matchResult!!.groups[2]!!.value).map { it.groupValues[1] }.toList()
                val buttonOperations = buttonsString
                    .map { s -> s.split(",").map { it.toInt() } }
                    .map { ButtonOperation(it) }
                val joltages = matchResult.groups[3]!!.value
                println("Processing $joltages")
                val buttonPresses = fewestTotalPressesPart2(joltages, buttonOperations)
                println("Processed $joltages, value = $buttonPresses")
                buttonPresses
            }
    }

    private fun fewestTotalPressesPart2(desiredOutput: String, buttonOps: List<ButtonOperation>): Long {
        val desiredList = desiredOutput.split(",").map { it.toInt() }.toList()
        val initialList = (1..desiredList.size).map { _ -> 0}.toList()
        val cachedResults = mutableMapOf<List<Int>, Long>()
        fewestTotalPressesRecPart2Try2(desiredList, initialList, 0L, buttonOps, cachedResults)
        return cachedResults[desiredList]!!
    }

    private fun fewestTotalPressesRecPart2(
        desiredOutput: List<Int>,
        currentOutput: List<Int>,
        buttonPressCount: Long,
        buttonOps: List<ButtonOperation>,
        cachedResults: MutableMap<List<Int>, Long>
    ): Long? {
//        val fewestTotalSoFar = cachedResults[desiredOutput]
//        if (fewestTotalSoFar != null && fewestTotalSoFar < buttonPressCount) return null
        if (cachedResults.contains(desiredOutput)) return null
        val cachedResult = cachedResults[currentOutput]
        if (cachedResult == null || buttonPressCount < cachedResult) {
            cachedResults[currentOutput] = buttonPressCount
            return if (desiredOutput != currentOutput) {
                buttonOps.map { buttonOp -> buttonOp.transformList(currentOutput) }
                    .filterNot { a -> a.filterIndexed { idx, v -> v > desiredOutput[idx] }.any() }
                    .distinct()
                    .sortedWith { a1, a2 -> a1.score(desiredOutput).compareTo(a2.score(desiredOutput)) }
                    .mapNotNull { newOutput -> fewestTotalPressesRecPart2(desiredOutput, newOutput, buttonPressCount + 1L, buttonOps, cachedResults) }
                    .minOrNull()
            } else {
                buttonPressCount
            }
        }
        return null
    }

    private fun fewestTotalPressesRecPart2Try2(
        desiredOutput: List<Int>,
        currentOutput: List<Int>,
        buttonPressCount: Long,
        buttonOps: List<ButtonOperation>,
        cachedResults: MutableMap<List<Int>, Long>
    ): Long? {
        if (currentOutput.filterIndexed { idx, v -> v > desiredOutput[idx] }.any()) return null
        val cachedValue = cachedResults[currentOutput]
        if (cachedValue == null || cachedValue > buttonPressCount) {
            cachedResults[currentOutput] = buttonPressCount
        } else {
            return null
        }
        if (desiredOutput == currentOutput) return buttonPressCount
        return buttonOps.map { buttonOp -> buttonOp.transformList(currentOutput) }
            .filterNot { it.filterIndexed { idx, v -> v > desiredOutput[idx] }.any() }
            .sortedWith { a1, a2 -> a1.score(desiredOutput).compareTo(a2.score(desiredOutput)) }
            //only keep the ones with the lowest score
            .mapNotNull { newOutput -> fewestTotalPressesRecPart2(desiredOutput, newOutput, buttonPressCount + 1L, buttonOps, cachedResults) }
            .minOrNull()
    }

    private fun List<Int>.score(desiredOutput: List<Int>) = this.mapIndexed { idx, value -> desiredOutput[idx] - value }.sum()

}