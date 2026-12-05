package common

/**
 * Immutable 2D grid. Coordinates are (x = row, y = column), as in the previous years' code.
 */
data class Matrix<T>(val matrix: List<List<T>>) {

    val rowCount = matrix.size
    val colCount = matrix.firstOrNull()?.size ?: 0
    private val cells: List<List<Value<T>>> by lazy {
        List(rowCount) { r -> List(colCount) { c -> Value(matrix[r][c], Pair(r, c)) } }
    }

    fun at(rowCol: Pair<Int, Int>) = at(rowCol.first, rowCol.second)

    fun at(row: Int, col: Int): Value<T>? =
        if (contains(row, col)) cells[row][col] else null

    fun contains(rowCol: Pair<Int, Int>) = contains(rowCol.first, rowCol.second)

    fun contains(row: Int, col: Int) = row in 0..<rowCount && col in 0..<colCount

    fun values(): List<Value<T>> = cells.flatten()

    fun row(row: Int): List<T> = matrix[row]

    fun column(col: Int): List<T> = matrix.map { it[col] }

    fun findFirst(t: T): Value<T>? = values().firstOrNull { it.value == t }

    fun findAll(t: T): List<Value<T>> = values().filter { it.value == t }

    fun count(predicate: (T) -> Boolean) = matrix.sumOf { row -> row.count(predicate) }

    fun <R> map(transform: (Value<T>) -> R): Matrix<R> =
        Matrix(matrix.mapIndexed { row, rowContent -> rowContent.mapIndexed { col, v -> transform(Value(v, Pair(row, col))) } })

    fun transpose() = Matrix(List(colCount) { column(it) })

    /** Returns a copy with one cell replaced; only the affected row is rebuilt. */
    fun set(rowCol: Pair<Int, Int>, value: T): Matrix<T> {
        require(contains(rowCol)) { "$rowCol is outside the ${colCount}x$rowCount matrix" }
        return Matrix(matrix.mapIndexed { row, rowContent ->
            if (row == rowCol.first) rowContent.mapIndexed { col, v -> if (col == rowCol.second) value else v } else rowContent
        })
    }

    fun set(row: Int, col: Int, value: T) = set(Pair(row, col), value)

    /** In-bounds orthogonal neighbours of [rowCol]. */
    fun neighbours(rowCol: Pair<Int, Int>): List<Value<T>> =
        Direction.entries.mapNotNull { at(it.move(rowCol)) }

    /** In-bounds neighbours of [rowCol] including diagonals. */
    fun neighboursWithDiagonals(rowCol: Pair<Int, Int>): List<Value<T>> =
        combineIntoPairs(-1..1)
            .filter { it != Pair(0, 0) }
            .mapNotNull { at(rowCol.first + it.first, rowCol.second + it.second) }

    fun allValidDirections(v: Value<T>): List<DirectionalValue<T>> =
        Direction.allDirections(v.rowCol).mapNotNull { (rowCol, direction) ->
            at(rowCol)?.let { DirectionalValue(it.value, it.rowCol, direction) }
        }

    override fun toString() = matrix.joinToString("\n") { it.joinToString("") }

    fun print() = println(this)

    open class Value<T>(val value: T, val rowCol: Pair<Int, Int>) {
        val row get() = rowCol.first
        val col get() = rowCol.second

        override fun toString() = "Value(row=$row, col=$col, value=$value)"

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Value<*>) return false
            return value == other.value && rowCol == other.rowCol
        }

        override fun hashCode() = 31 * (value?.hashCode() ?: 0) + rowCol.hashCode()
    }

    class DirectionalValue<T>(value: T, rowCol: Pair<Int, Int>, val direction: Direction) : Value<T>(value, rowCol)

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
