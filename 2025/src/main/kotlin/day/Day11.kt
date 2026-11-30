package day

import common.DailyChallenge
import common.Input

class Day11 : DailyChallenge {
    override fun puzzle1(input: Input): Long {
        val devices = input.values.associate {
            it.substringBefore(":") to it.substringAfter(" ").split(" ")
        }
        return followPath("you", "out", devices)
    }

    override fun puzzle2(input: Input): Long {
        val devices = input.values.associate {
            it.substringBefore(":") to it.substringAfter(" ").split(" ")
        }
        return followPath("svr", "dac", devices) * followPath("dac", "fft", devices) * followPath("fft", "out", devices) +
                followPath("svr", "fft", devices) * followPath("fft", "dac", devices) * followPath("dac", "out", devices)
    }

    private fun followPath(
        source: String,
        target: String,
        devices: Map<String, List<String>>,
        memory: MutableMap<String, Long> = mutableMapOf()
    ): Long =
        if (source == target) 1L
        else memory.getOrPut(source) {
            devices[source]?.sumOf { next ->
                followPath(next, target, devices, memory)
            } ?: 0
        }
}