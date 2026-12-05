package day

import common.DailyChallenge
import common.Input

class Day5 : DailyChallenge {
    override fun puzzle1(input: Input): Any {
        val buttons = parseButtons(input.singleValue)
        val buttonCombinations = generateButtonCombinations(buttons)
        return buttonCombinations.map { operate(it) }.distinct().sum()
    }

    private fun parseButtons(input: String): List<Button> {
        val regex = Regex("""\[([^\[\]]+)]""")
        return regex.findAll(input)
            .map { it.groupValues[1] }
            .map { parseButton(it) }
            .toList()
    }

    private fun parseButton(input: String): Button {
        return when {
            input.toIntOrNull() != null -> Append(input.first())
            input.first() == '*' -> Multiply(input.last())
            input.first() == '/' -> Divide(input.last())
            input.substring(1, 3) == "->" -> Replace(input.first(), input.last())
            input == "oct" -> Oct
            input == "bksp" -> Backspace
            else -> error("Invalid input")
        }
    }

    private fun operate(buttons: List<Button>) = buttons.fold(0L) { acc, butt -> butt.apply(acc) }

    private sealed interface Button {
        fun apply(input: Long): Long

        fun applySafely(input: Long) = apply(input).let { if (it.toString().length > 4) input else it }
    }

    private data class Append(val digit: Char) : Button {
        override fun apply(input: Long): Long {
            return input * 10L + digit.digitToInt()
        }
    }

    private data class Multiply(val digit: Char) : Button {
        override fun apply(input: Long): Long {
            return input * digit.digitToInt()
        }
    }

    private data class Divide(val digit: Char) : Button {
        override fun apply(input: Long): Long {
            return input / digit.digitToInt()
        }
    }

    private data class Replace(val oldDigit: Char, val newDigit: Char) : Button {
        override fun apply(input: Long): Long {
            return input.toString().replace(oldDigit.toString(), newDigit.toString()).toLong()
        }
    }

    private object Oct : Button {
        override fun apply(input: Long): Long {
            return "%o".format(input).toLong()
        }
    }

    private object Backspace : Button {
        override fun apply(input: Long): Long {
            return input / 10
        }
    }

    private fun generateButtonCombinations(buttons: List<Button>, maxLength: Int = 3): List<List<Button>> =
        generateSequence(listOf(emptyList<Button>())) { combos ->
            combos.flatMap { combo -> buttons.map { combo + it } }
        }.drop(1).take(maxLength).flatten().toList()

    override fun puzzle2(input: Input): Any {
        val buttons = parseButtons(input.singleValue)

        val obtainedNumbers = mutableSetOf(0L)
//        operateDFS(buttons, 0L, obtainedNumbers)
        operateBFS(buttons, listOf(0L), obtainedNumbers)
        return obtainedNumbers.sum()
    }

    private fun operateDFS(buttons: List<Button>, value: Long, alreadyVisited: MutableSet<Long>) {
        if (!alreadyVisited.add(value)) return
        buttons.forEach {
            operateDFS(buttons, it.applySafely(value), alreadyVisited)
        }
    }

    private fun operateBFS(buttons: List<Button>, values: List<Long>, alreadyVisited: MutableSet<Long>) {
        if (values.isEmpty()) return
        val nextValues = buttons.flatMap { b -> values.map { b.applySafely(it) } }.filter { alreadyVisited.add(it) }
        operateBFS(buttons, nextValues, alreadyVisited)
    }
}
