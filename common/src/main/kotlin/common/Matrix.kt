package common

/**
 * Immutable 2D grid. Coordinates are (x = row, y = column), as in the previous years' code.
 */
data class Matrix<T>(val matrix: List<List<T>>) {

    val xCount = matrix.size
    val yCount = matrix.firstOrNull()?.size ?: 0

    fun at(xy: Pair<Int, Int>) = at(xy.first, xy.second)

    fun at(x: Int, y: Int): Value<T>? {
        if (!contains(x, y)) return null
        return Value(matrix[x][y], Pair(x, y))
    }

    fun contains(xy: Pair<Int, Int>) = contains(xy.first, xy.second)

    fun contains(x: Int, y: Int) = x in 0..<xCount && y in 0..<yCount

    fun values(): List<Value<T>> =
        matrix.flatMapIndexed { x, row -> row.mapIndexed { y, v -> Value(v, Pair(x, y)) } }

    fun row(x: Int): List<T> = matrix[x]

    fun column(y: Int): List<T> = matrix.map { it[y] }

    fun findFirst(t: T): Value<T>? = values().firstOrNull { it.value == t }

    fun findAll(t: T): List<Value<T>> = values().filter { it.value == t }

    fun count(predicate: (T) -> Boolean) = matrix.sumOf { row -> row.count(predicate) }

    fun <R> map(transform: (Value<T>) -> R): Matrix<R> =
        Matrix(matrix.mapIndexed { x, row -> row.mapIndexed { y, v -> transform(Value(v, Pair(x, y))) } })

    fun transpose() = Matrix(List(yCount) { column(it) })

    /** Returns a copy with one cell replaced; only the affected row is rebuilt. */
    fun set(xy: Pair<Int, Int>, value: T): Matrix<T> {
        require(contains(xy)) { "$xy is outside the ${xCount}x$yCount matrix" }
        return Matrix(matrix.mapIndexed { x, row ->
            if (x == xy.first) row.mapIndexed { y, v -> if (y == xy.second) value else v } else row
        })
    }

    fun set(x: Int, y: Int, value: T) = set(Pair(x, y), value)

    /** In-bounds orthogonal neighbours of [xy]. */
    fun neighbours(xy: Pair<Int, Int>): List<Value<T>> =
        Direction.entries.mapNotNull { at(it.move(xy)) }

    /** In-bounds neighbours of [xy] including diagonals. */
    fun neighboursWithDiagonals(xy: Pair<Int, Int>): List<Value<T>> =
        combineIntoPairs(-1..1)
            .filter { it != Pair(0, 0) }
            .mapNotNull { at(xy.first + it.first, xy.second + it.second) }

    fun allValidDirections(v: Value<T>): List<DirectionalValue<T>> =
        Direction.allDirections(v.xy).mapNotNull { (xy, direction) ->
            at(xy)?.let { DirectionalValue(it.value, it.xy, direction) }
        }

    override fun toString() = matrix.joinToString("\n") { it.joinToString("") }

    fun print() = println(this)

    open class Value<T>(val value: T, val xy: Pair<Int, Int>) {
        val x get() = xy.first
        val y get() = xy.second

        override fun toString() = "Value(x=$x, y=$y, value=$value)"

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Value<*>) return false
            return value == other.value && xy == other.xy
        }

        override fun hashCode() = 31 * (value?.hashCode() ?: 0) + xy.hashCode()
    }

    class DirectionalValue<T>(value: T, xy: Pair<Int, Int>, val direction: Direction) : Value<T>(value, xy)

    enum class Direction(val dx: Int, val dy: Int) {
        UP(-1, 0),
        LEFT(0, -1),
        DOWN(1, 0),
        RIGHT(0, 1);

        fun move(p: Pair<Int, Int>) = Pair(p.first + dx, p.second + dy)

        fun moveNTimes(p: Pair<Int, Int>, n: Int) = Pair(p.first + dx * n, p.second + dy * n)

        fun opposite() = when (this) {
            UP -> DOWN
            DOWN -> UP
            LEFT -> RIGHT
            RIGHT -> LEFT
        }

        fun turnRight() = when (this) {
            UP -> RIGHT
            RIGHT -> DOWN
            DOWN -> LEFT
            LEFT -> UP
        }

        fun turnLeft() = turnRight().opposite()

        companion object {
            fun allDirections(p: Pair<Int, Int>) = entries.map { Pair(it.move(p), it) }

            fun fromChar(c: Char) = when (c) {
                '^', 'U' -> UP
                'v', 'D' -> DOWN
                '<', 'L' -> LEFT
                '>', 'R' -> RIGHT
                else -> throw IllegalArgumentException("Not a direction: $c")
            }
        }
    }
}
