package common

import java.util.PriorityQueue

/** Fewest steps from [start] to a node satisfying [isGoal], or null if unreachable. */
fun <N> bfs(start: N, isGoal: (N) -> Boolean, neighbours: (N) -> Iterable<N>): Int? {
    val seen = mutableSetOf(start)
    var frontier = listOf(start)
    var steps = 0
    while (frontier.isNotEmpty()) {
        if (frontier.any(isGoal)) return steps
        frontier = frontier.flatMap(neighbours).filter { seen.add(it) }
        steps++
    }
    return null
}

/** Every node reachable from [start] (including [start]). */
fun <N> reachable(start: N, neighbours: (N) -> Iterable<N>): Set<N> {
    val seen = mutableSetOf(start)
    val stack = ArrayDeque(listOf(start))
    while (stack.isNotEmpty()) {
        neighbours(stack.removeLast()).forEach { if (seen.add(it)) stack.addLast(it) }
    }
    return seen
}

/** Cheapest cost from [start] to a node satisfying [isGoal], or null if unreachable. Edge costs must be non-negative. */
fun <N> dijkstra(start: N, isGoal: (N) -> Boolean, neighbours: (N) -> Iterable<Pair<N, Long>>): Long? {
    val best = mutableMapOf(start to 0L)
    val queue = PriorityQueue<Pair<N, Long>>(compareBy { it.second }).apply { add(start to 0L) }
    while (queue.isNotEmpty()) {
        val (node, cost) = queue.poll()
        if (cost > best.getValue(node)) continue
        if (isGoal(node)) return cost
        for ((next, edge) in neighbours(node)) {
            require(edge >= 0) { "Negative edge cost $edge" }
            val newCost = cost + edge
            if (newCost < (best[next] ?: Long.MAX_VALUE)) {
                best[next] = newCost
                queue.add(next to newCost)
            }
        }
    }
    return null
}

/** Number of distinct paths from [from] to [to] in a DAG (memoised). */
fun <N> countPaths(from: N, to: N, neighbours: (N) -> Iterable<N>): Long {
    val memo = mutableMapOf<N, Long>()
    fun count(node: N): Long =
        if (node == to) 1 else memo.getOrPut(node) { neighbours(node).sumOf(::count) }
    return count(from)
}
