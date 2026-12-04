package day

import common.DailyChallenge
import common.Input

class Day4 : DailyChallenge {

    override fun puzzle1(input: Input) = input.values.sumOf { line -> shortestSeq(line) }

    override fun puzzle2(input: Input) = input.values.joinToString("").let { shortestSeq(it) }

    private fun shortestSeq(line: String, seq: String = line.first().toString()): Int {
        if (isSequenceValid(seq, line)) {
            return seq.length
        }
        return shortestSeq(line, seq + line[seq.length])
    }

    fun isSequenceValid(seq: String, line: String) = seq.indices.all { idx -> isSequenceCharValid(seq, line, idx) }
    fun isSequenceCharValid(seq: String, line: String, charIdx: Int): Boolean {
        val distinctCharsAtPos = line.toCharArray().filterIndexed { index, c -> (index - charIdx) % seq.length == 0 && c != '?' }.distinct()
        return distinctCharsAtPos.size <= 1
    }

}