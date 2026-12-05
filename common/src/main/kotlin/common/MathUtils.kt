package common

import kotlin.math.abs

tailrec fun gcd(a: Long, b: Long): Long = if (b == 0L) abs(a) else gcd(b, a % b)

fun lcm(a: Long, b: Long): Long = if (a == 0L || b == 0L) 0 else abs(a / gcd(a, b) * b)

fun Iterable<Long>.lcm(): Long = fold(1L) { acc, v -> lcm(acc, v) }

fun modPow(base: Long, exponent: Long, modulus: Long): Long {
    require(exponent >= 0 && modulus > 0) { "exponent must be >= 0 and modulus > 0" }
    var result = 1L % modulus
    var b = base.mod(modulus)
    var e = exponent
    while (e > 0) {
        if (e and 1L == 1L) result = Math.multiplyExact(result, b) % modulus
        b = Math.multiplyExact(b, b) % modulus
        e = e shr 1
    }
    return result
}

fun manhattan(a: Pair<Int, Int>, b: Pair<Int, Int>) = abs(a.first - b.first) + abs(a.second - b.second)

fun conversion(value: Long, base: Int): Long {
    require(value >= 0) { "value must be >= 0" }
    require(base in 2..10) { "base must be in 2..10" }
    var remaining = value
    var place = 1L
    var result = 0L
    while (remaining > 0) {
        result += remaining % base * place
        remaining /= base
        place *= 10
    }
    return result
}