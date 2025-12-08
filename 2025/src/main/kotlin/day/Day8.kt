package day

import common.DailyChallenge
import common.Input
import kotlin.math.sqrt

class Day8 : DailyChallenge {

    data class Point(val x: Long, val y: Long, val z: Long) : Comparable<Point> {
        fun distance(other: Point): Long {
            val a1 = (other.x - x) * (other.x - x) + (other.y - y) * (other.y - y) + (other.z - z) * (other.z - z)
            return sqrt(a1.toDouble()).toLong()
        }

        override fun compareTo(other: Point): Int {
            return (x + y + z).compareTo(other.x + other.y + other.z)
        }

    }

    data class Circuits(val circuits: MutableMap<Point, Circuit> = mutableMapOf()) {

        var lastP1: Point? = null
        var lastP2: Point? = null

        fun add(p1: Point, p2: Point) {
            val c1 = circuits[p1]
            val c2 = circuits[p2]
            if (c1 == null && c2 == null) {
                val circuit = Circuit(mutableListOf(p1, p2))
                circuits[p1] = circuit
                circuits[p2] = circuit
            } else if (c1 == null) {
                c2!!.add(p1)
                circuits[p1] = c2
            } else if (c2 == null) {
                c1.add(p2)
                circuits[p2] = c1
            } else if (c1 != c2) {
                c1.merge(c2)
                circuits.filterValues { it == c2 }.forEach { (k, v) -> circuits[k] = c1 }
            }
            lastP1 = p1
            lastP2 = p2
            println("Adding $p1 and $p2 = ${p1.distance(p2)}" )
        }

    }

    data class Circuit(val points: MutableList<Point>) {
        fun add(p: Point) = points.add(p)

        fun merge(other: Circuit) = points.addAll(other.points)

        fun size() = points.size.toLong()
    }

    override fun puzzle1(input: Input): Long {
        val points = input.values.map { it.split(",").let { (x, y, z) -> Point(x.toLong(), y.toLong(), z.toLong()) } }

        val distances = points.flatMap { p1 ->
            points.filter { it != p1 }.map { p2 ->
                Pair(Pair(p1, p2), p1.distance(p2))
            }
        }
        val circuits = Circuits()
        distances.sortedBy { it.second }.take(10 * 2).filterIndexed { i, _ -> i % 2 == 0 }
            .forEach { (p, _) -> circuits.add(p.first, p.second) }

        return circuits.circuits.values.distinct().map { it.size() }.sortedBy { it }.reversed().take(3).fold(1L) { acc, i -> acc * i }
    }

    override fun puzzle2(input: Input): Long {
        val points = input.values.map { it.split(",").let { (x, y, z) -> Point(x.toLong(), y.toLong(), z.toLong()) } }

        val distances = points.flatMap { p1 ->
            points.filter { it != p1 }.map { p2 ->
                Pair(Pair(p1, p2), p1.distance(p2))
            }
        }
        val circuits = Circuits()
        val maxBoxes = input.values.size.toLong()
        val sortedByDistance = distances.sortedBy { it.second }.filterIndexed { i, _ -> i % 2 == 0 }
        var idx = 0
        while (circuits.circuits.values.all { it.size() != maxBoxes }) {
            sortedByDistance[idx++].let { (p, _) -> circuits.add(p.first, p.second) }
        }
        return circuits.lastP1!!.x * circuits.lastP2!!.x
    }
}