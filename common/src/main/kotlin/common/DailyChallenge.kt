package common

import kotlin.time.measureTimedValue

interface DailyChallenge {

    fun dayNumber() = """\d+""".toRegex().find(javaClass.simpleName)!!.value.toInt()

    fun filepath(suffix: String) = "/day${dayNumber()}-${suffix}.txt"

    fun getInput(suffix: String) = Input.fromResource(filepath(suffix), javaClass)

    fun puzzle1(input: Input): Any
    fun puzzle2(input: Input): Any

    fun run() {
        val input = getInput("input")
        println("Running day ${dayNumber()} challenge")
        listOf<Pair<String, (Input) -> Any>>("Puzzle 1" to ::puzzle1, "Puzzle 2" to ::puzzle2).forEach { (name, puzzle) ->
            val (answer, time) = measureTimedValue { puzzle(input) }
            println("$name: $answer")
            println("Time taken: $time")
        }
    }
}
