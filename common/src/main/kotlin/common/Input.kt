package common

private val INT_REGEX = Regex("-?\\d+")

class Input(val content: String) {

    val values: List<String> = content.lines()
    val singleValue: String get() = values.first()

    fun toInt() = values.map { it.toInt() }
    fun toLong() = values.map { it.toLong() }
    fun toLongList(sep: String = "") = toList(sep) { it.toLong() }
    fun toIntList(sep: String = "") = toList(sep) { it.toInt() }
    fun toStringList(sep: String = "") = toList(sep) { it }

    fun <T> toList(sep: String = "", transform: (String) -> T) =
        values.map { line -> line.split(sep).filter { it.isNotBlank() }.map(transform) }

    fun toStringPairs(sep: String = " ") = toPairs(sep) { it }

    fun <T> toPairs(sep: String = " ", transform: (String) -> T) =
        values.map { line -> line.split(sep).let { Pair(transform(it[0]), transform(it[1])) } }

    /** Every (possibly negative) integer found on each line, ignoring anything else. */
    fun ints() = values.map { line -> INT_REGEX.findAll(line).map { it.value.toInt() }.toList() }

    /** Every (possibly negative) integer found on each line, ignoring anything else. */
    fun longs() = values.map { line -> INT_REGEX.findAll(line).map { it.value.toLong() }.toList() }

    /** Lines grouped into blocks separated by blank lines, each line mapped through [transform]. */
    fun <T> split(transform: (String) -> T): List<List<T>> =
        blocks().map { block -> block.map(transform) }

    /** Lines grouped into blocks separated by blank lines. */
    fun blocks(): List<List<String>> =
        content.split(Regex("\\R\\s*\\R")).filter { it.isNotBlank() }.map { it.lines() }

    fun toStringMatrix() = Matrix(toStringList())
    fun toCharMatrix() = Matrix(values.map { it.toList() })
    fun toIntMatrix() = Matrix(toIntList())
    fun toLongMatrix() = Matrix(toLongList())

    companion object {
        /** Reads a classpath resource using [loader]'s class loader, failing with the missing path in the message. */
        fun fromResource(path: String, loader: Class<*>): Input {
            val resource = loader.getResource(path)
                ?: error("Resource $path not found on the classpath (did you download the input?)")
            return Input(resource.readText().trimEnd())
        }
    }
}
