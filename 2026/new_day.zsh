#!/bin/zsh
# Usage: ./new_day.zsh <day> [<day> ...]  — scaffolds source, test and resource files; never overwrites existing files.
for day in "$@"; do
  main="src/main/kotlin/day/Day$day.kt"
  test="src/test/kotlin/day/Day${day}Test.kt"
  [[ -e $main ]] || cat > $main <<KT
package day

import common.DailyChallenge
import common.Input

class Day$day : DailyChallenge {
    override fun puzzle1(input: Input): Any {
        TODO()
    }

    override fun puzzle2(input: Input): Any {
        TODO()
    }
}
KT
  [[ -e $test ]] || cat > $test <<KT
package day

import DailyChallengeTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

internal class Day${day}Test : DailyChallengeTest {

    private val challenge = Day$day()

    @Disabled("Not solved yet")
    @Test
    fun \`puzzle 1\`() {
        val result = puzzle1(challenge)
        assertEquals(0L, result)
    }

    @Disabled("Not solved yet")
    @Test
    fun \`puzzle 2\`() {
        val result = puzzle2(challenge)
        assertEquals(0L, result)
    }
}
KT
  touch "src/main/resources/day$day-input.txt" "src/test/resources/day$day-test-input.txt"
done
