package common

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class InputTest {
    private val input = Input("1 2 3\n-4 five 6\n\n7 8\n9")

    @Test
    fun `parses lines and numbers`() {
        assertEquals(listOf(listOf(1, 2, 3)), Input("1 2 3").toIntList(" "))
        assertEquals(listOf(listOf(1, 2, 3), listOf(-4, 6), emptyList(), listOf(7, 8), listOf(9)), input.ints())
        assertEquals(listOf("a" to "b"), Input("a b").toStringPairs())
        assertEquals(listOf(3 to 4), Input("3 4").toPairs(" ") { it.toInt() })
    }

    @Test
    fun `splits into blocks on blank lines`() {
        assertEquals(listOf(listOf("1 2 3", "-4 five 6"), listOf("7 8", "9")), input.blocks())
        assertEquals(listOf(listOf(2, 3), listOf(1)), Input("ab\ncde\n\nf").split { it.length })
    }

    @Test
    fun `builds matrices`() {
        val m = Input("ab\ncd").toCharMatrix()
        assertEquals('c', m.at(1, 0)?.value)
        assertEquals("ab\ncd", Input("ab\ncd").toStringMatrix().toString())
    }

    @Test
    fun `missing resource reports its path`() {
        val e = assertFailsWith<IllegalStateException> { Input.fromResource("/nope.txt", InputTest::class.java) }
        assertEquals(true, e.message!!.contains("/nope.txt"))
    }
}

class MatrixTest {
    private val m = Matrix(listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)))

    @Test
    fun `bounds`() {
        assertNull(m.at(3, 0))
        assertNull(m.at(-1, 0))
        assertEquals(6, m.at(1, 2)?.value)
        assertEquals(true, m.contains(2 to 2))
    }

    @Test
    fun `set is immutable and rebuilds only the cell`() {
        val changed = m.set(1, 1, 0)
        assertEquals(5, m.at(1, 1)?.value)
        assertEquals(0, changed.at(1, 1)?.value)
        assertFailsWith<IllegalArgumentException> { m.set(3, 3, 0) }
    }

    @Test
    fun `neighbours`() {
        assertEquals(listOf(2, 4), m.neighbours(0 to 0).map { it.value }.sorted())
        assertEquals(8, m.neighboursWithDiagonals(1 to 1).size)
        assertEquals(3, m.neighboursWithDiagonals(0 to 0).size)
    }

    @Test
    fun `finds and transposes`() {
        assertEquals(1 to 2, m.findFirst(6)?.rowCol)
        assertEquals(listOf(listOf(1, 4, 7), listOf(2, 5, 8), listOf(3, 6, 9)), m.transpose().matrix)
        assertEquals(listOf(3, 6, 9), m.column(2))
        assertEquals(4, m.count { it % 2 == 0 })
    }

    @Test
    fun `directions`() {
        assertEquals(Matrix.Direction.RIGHT, Matrix.Direction.UP.turnRight())
        assertEquals(Matrix.Direction.LEFT, Matrix.Direction.UP.turnLeft())
        assertEquals(3 to 5, Matrix.Direction.DOWN.moveNTimes(0 to 5, 3))
        assertEquals(Matrix.Direction.DOWN, Matrix.Direction.fromChar('v'))
    }
}

class CollectionsTest {
    @Test
    fun `pairs combinations transpose`() {
        assertEquals(listOf(1 to 2, 1 to 3, 2 to 3), listOf(1, 2, 3).pairs())
        assertEquals(listOf(listOf(1, 2), listOf(1, 3), listOf(2, 3)), listOf(1, 2, 3).combinations(2))
        assertEquals(listOf(emptyList()), listOf(1, 2).combinations(0))
        assertEquals(emptyList(), listOf(1).combinations(2))
        assertEquals(listOf(listOf(1, 3), listOf(2, 4)), listOf(listOf(1, 2), listOf(3, 4)).transpose())
    }

    @Test
    fun `permutations and products`() {
        assertEquals(6, permute(listOf(1, 2, 3)).toSet().size)
        assertEquals(listOf(listOf(1, 3), listOf(1, 4), listOf(2, 3), listOf(2, 4)), (listOf(1, 2) * listOf(3, 4)).map { it.toList() })
        assertEquals(24L, listOf(2L, 3L, 4L).product())
        assertEquals(listOf(0, 2), listOf("a", "b", "a").indexesOf("a"))
    }

    @Test
    fun `merges ranges`() {
        assertEquals(listOf(1L..7L, 10L..12L), listOf(5L..7L, 1L..3L, 4L..5L, 10L..12L, 11L..11L).mergeOverlapping())
    }
}

class MathTest {
    @Test
    fun `gcd lcm`() {
        assertEquals(6L, gcd(12, 18))
        assertEquals(6L, gcd(-12, 18))
        assertEquals(36L, lcm(12, 18))
        assertEquals(60L, listOf(3L, 4L, 5L).lcm())
        assertEquals(0L, lcm(0, 5))
    }

    @Test
    fun `modPow`() {
        assertEquals(445L, modPow(4, 13, 497))
        assertEquals(0L, modPow(5, 3, 1))
        assertEquals(1L, modPow(7, 0, 13))
    }

    @Test
    fun `manhattan`() = assertEquals(7, manhattan(0 to 0, 3 to -4))

    @Test
    fun `conversion to octal`() {
        assertEquals(0L, conversion(0, 8))
        assertEquals(7L, conversion(7, 8))
        assertEquals(10L, conversion(8, 8))
        assertEquals(11L, conversion(9, 8))
        assertEquals(77L, conversion(63, 8))
        assertEquals(100L, conversion(64, 8))
        assertEquals(144L, conversion(100, 8))
        assertEquals(777L, conversion(511, 8))
        assertEquals(10000L, conversion(4096, 8))
        assertEquals(361100L, conversion(123456, 8))
    }

    @Test
    fun `conversion to binary`() {
        assertEquals(0L, conversion(0, 2))
        assertEquals(1L, conversion(1, 2))
        assertEquals(10L, conversion(2, 2))
        assertEquals(101L, conversion(5, 2))
        assertEquals(1010L, conversion(10, 2))
        assertEquals(11111111L, conversion(255, 2))
        assertEquals(10000000000L, conversion(1024, 2))
    }

    @Test
    fun `conversion to other bases`() {
        assertEquals(10L, conversion(3, 3))
        assertEquals(22L, conversion(8, 3))
        assertEquals(100L, conversion(9, 3))
        assertEquals(44L, conversion(24, 5))
        assertEquals(100L, conversion(25, 5))
        assertEquals(88L, conversion(80, 9))
        assertEquals(100L, conversion(81, 9))
    }

    @Test
    fun `conversion to base 10 is the identity`() {
        listOf(0L, 7L, 10L, 99L, 123456L).forEach { assertEquals(it, conversion(it, 10)) }
    }

    @Test
    fun `conversion agrees with the JDK for bases 2 to 10`() {
        (2..10).forEach { base ->
            (0L..5000L).forEach {
                assertEquals(it.toString(base).toLong(), conversion(it, base), "$it in base $base")
            }
        }
    }
}

class GraphTest {
    private val graph = mapOf(
        "a" to listOf("b", "c"), "b" to listOf("d"), "c" to listOf("d"), "d" to listOf("e"), "e" to emptyList(), "x" to listOf("a")
    )

    @Test
    fun `bfs`() {
        assertEquals(3, bfs("a", { it == "e" }) { graph.getValue(it) })
        assertEquals(0, bfs("a", { it == "a" }) { graph.getValue(it) })
        assertNull(bfs("e", { it == "a" }) { graph.getValue(it) })
    }

    @Test
    fun `reachable`() {
        assertEquals(setOf("a", "b", "c", "d", "e"), reachable("a") { graph.getValue(it) })
    }

    @Test
    fun `dijkstra picks cheapest`() {
        val edges = mapOf(
            "s" to listOf("a" to 1L, "b" to 10L), "a" to listOf("b" to 2L, "t" to 20L), "b" to listOf("t" to 1L), "t" to emptyList()
        )
        assertEquals(4L, dijkstra("s", { it == "t" }) { edges.getValue(it) })
        assertNull(dijkstra("t", { it == "s" }) { edges.getValue(it) })
    }

    @Test
    fun `countPaths`() {
        assertEquals(2L, countPaths("a", "e") { graph.getValue(it) })
    }
}
