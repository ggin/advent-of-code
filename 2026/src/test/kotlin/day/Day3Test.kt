package day

import DailyChallengeTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

internal class Day3Test : DailyChallengeTest {

    private val challenge = Day3()

    @Test
    fun `puzzle 1`() {
        val result = puzzle1(challenge)
        assertEquals(91L, result)
    }

    @Test
    fun `puzzle 2`() {
        val result = puzzle2(challenge)
        assertEquals(196L, result)
    }
}
