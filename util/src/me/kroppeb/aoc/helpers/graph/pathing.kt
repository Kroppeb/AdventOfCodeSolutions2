package me.kroppeb.aoc.helpers.graph

import me.kroppeb.aoc.helpers.Loggable
import me.kroppeb.aoc.helpers.collections.extensions.*
import me.kroppeb.aoc.helpers.g
import me.kroppeb.aoc.helpers.sint.Sint
import me.kroppeb.aoc.helpers.sint.s
import me.kroppeb.aoc.helpers.sint.sumOf
import java.util.*

public data class BfsResult<out State>(val path: List<State>) : Loggable {
	public val start: State get() = path.first()
	public val end: State get() = path.last()
	public val length: Int get() = path.size - 1

	override fun getCopyString(): String = length.toString()

	override fun toString(): String {
		return "BfsResult(start=$start, end=$end, length=$length)"
	}
}

public data class Res<State>(val state: State?, val dist: Int) : Loggable {
	val first: State? get() = state
	val second: Int get() = dist
	override fun getCopyString(): String = dist.toString()
}

public inline fun <State> bfsOld(start: State, isEnd: (State) -> Boolean, next: (State) -> Iterable<State>): Res<State> = bfsLOld(listOf(start), isEnd, next)


public inline fun <State> bfsLOld(starts: Iterable<State>, isEnd: (State) -> Boolean, next: (State) -> Iterable<State>): Res<State> {
	val seen = starts.toMutableSet()
	var queue = starts.toMutableList()
	var nextQueue = mutableListOf<State>()
	var dist = -1

	while (queue.isNotEmpty()) {
//		if (dist % 100 == 0)
//			println("dist:$dist, seen: ${seen.size}, queue: ${queue.size}")
		dist++
		for (current in queue) {
			if (isEnd(current)) return Res(current, dist)

			for (i in next(current)) {
				if (seen.add(i))
					nextQueue.add(i)
			}
		}
		val p = nextQueue
		nextQueue = queue
		queue = p
		nextQueue.clear()
	}
	return Res(null, dist)
}


public inline fun <State> bfsDistOld(
	start: State,
	isEnd: (State, Int) -> Boolean,
	next: (State, Int) -> Iterable<State>
): Res<State> = bfsLDistOld(listOf(start), isEnd, next)


public inline fun <State> bfsLDistOld(
	starts: Iterable<State>,
	isEnd: (State, Int) -> Boolean,
	next: (State, Int) -> Iterable<State>
): Res<State> {
	val seen = starts.toMutableSet()
	var queue = starts.toMutableList()
	var nextQueue = mutableListOf<State>()
	var dist = -1

	while (queue.isNotEmpty()) {
		// each dist needs its own "seen" set
		seen.clear()
//		if (dist % 100 == 0)
//			println("dist:$dist, seen: ${seen.size}, queue: ${queue.size}")
		dist++
		for (current in queue) {
			if (isEnd(current, dist)) return Res(current, dist)

			for (i in next(current, dist)) {
				if (seen.add(i))
					nextQueue.add(i)
			}
		}
		val p = nextQueue
		nextQueue = queue
		queue = p
		nextQueue.clear()
	}
	return Res(null, dist)
}


@PublishedApi
internal fun <State> backtrack(end: State, back: Map<State, State>): List<State> {
	val path = mutableListOf(end)
	var c = end
	while (true) {
		c = back[c] ?: break
		path += c
	}
	path.reverse()
	return path
}

public inline fun <State> bfs(
	start: State,
	isEnd: (State) -> Boolean,
	next: (State) -> Iterable<State>
): BfsResult<State>? = bfsL(listOf(start), isEnd, next)


public inline fun <State> bfsL(
	starts: Iterable<State>,
	isEnd: (State) -> Boolean,
	next: (State) -> Iterable<State>
): BfsResult<State>? {
	val seen = starts.toMutableSet()
	var queue = starts.toMutableList()
	var nextQueue = mutableListOf<State>()
	val back = mutableMapOf<State, State>()
	var dist = -1.s

	val progress = SearchProgress("bfs", "dist")
	while (queue.isNotEmpty()) {
//		if (dist % 100 == 0)
//			println("dist:$dist, seen: ${seen.size}, queue: ${queue.size}")
		dist++
		for (current in queue) {
		progress.tick(dist.l, seen.size, queue.size)
			if (isEnd(current)) {
				val path = backtrack(current, back)
				return BfsResult(path)
			}

			for (i in next(current)) {
				if (seen.add(i)) {
					nextQueue.add(i)
					back[i] = current
				}
			}
		}
		val p = nextQueue
		nextQueue = queue
		queue = p
		nextQueue.clear()
	}
	return null
}

public inline fun <State> bfsDist(
	start: State,
	isEnd: (State, Int) -> Boolean,
	next: (State, Int) -> Iterable<State>
): BfsResult<State>? = bfsLDist(listOf(start), isEnd, next)


public inline fun <State> bfsLDist(
	starts: Iterable<State>,
	isEnd: (State, Int) -> Boolean,
	next: (State, Int) -> Iterable<State>
): BfsResult<State>? {
	val seen = starts.toMutableSet()
	var queue = starts.toMutableList()
	var nextQueue = mutableListOf<State>()
	val back = mutableMapOf<Pair<State, Int>, Pair<State, Int>>()
	var dist = -1

	val progress = SearchProgress("bfsDist", "dist")
	while (queue.isNotEmpty()) {
		// each dist needs its own "seen" set
		seen.clear()
//		if (dist % 100 == 0)
//			println("dist:$dist, seen: ${seen.size}, queue: ${queue.size}")
		dist++
		for (current in queue) {
		progress.tick(dist.toLong(), seen.size, queue.size)
			if (isEnd(current, dist)) {
				val path = backtrack(current to dist, back).map { it.first }
				return BfsResult(path)
			}

			for (i in next(current, dist)) {
				if (seen.add(i)) {
					nextQueue.add(i)
					back[i to dist + 1] = current to dist
				}
			}
		}
		val p = nextQueue
		nextQueue = queue
		queue = p
		nextQueue.clear()
	}
	return null
}


public inline fun <State> dfsOld(start: State, isEnd: (State) -> Boolean, next: (State) -> Iterable<State>): Res<State> =
	dfsLOld(listOf(start), isEnd, next)


public inline fun <State> dfsLOld(starts: Iterable<State>, isEnd: (State) -> Boolean, next: (State) -> Iterable<State>): Res<State> {
	val seen = starts.toMutableSet()
	val stack = starts.mapTo(mutableListOf()) { it to 0 }
	var maxDist = 0

	while (stack.isNotEmpty()) {
		val (current, dist) = stack.removeLast()
		if (isEnd(current)) return Res(current, dist)
		maxDist = maxOf(maxDist, dist)

		for (i in next(current).reversed()) {
			if (seen.add(i))
				stack.add(i to dist + 1)
		}
	}
	return Res(null, maxDist)
}

public inline fun <State> dfsDistOld(
	start: State,
	isEnd: (State, Int) -> Boolean,
	next: (State, Int) -> Iterable<State>
): Res<State> = dfsLDistOld(listOf(start), isEnd, next)


public inline fun <State> dfsLDistOld(
	starts: Iterable<State>,
	isEnd: (State, Int) -> Boolean,
	next: (State, Int) -> Iterable<State>
): Res<State> {
	val seen = starts.map { it to 0 }.toMutableSet()
	val stack = starts.mapTo(mutableListOf()) { it to 0 }
	var maxDist = 0

	while (stack.isNotEmpty()) {
		val (current, dist) = stack.removeLast()
		if (isEnd(current, dist)) return Res(current, dist)
		maxDist = maxOf(maxDist, dist)

		for (i in next(current, dist).reversed()) {
			if (seen.add(i to dist + 1))
				stack.add(i to dist + 1)
		}
	}
	return Res(null, maxDist)
}


public inline fun <State> dfs(
	start: State,
	isEnd: (State) -> Boolean,
	next: (State) -> Iterable<State>
): BfsResult<State>? = dfsL(listOf(start), isEnd, next)


public inline fun <State> dfsL(
	starts: Iterable<State>,
	isEnd: (State) -> Boolean,
	next: (State) -> Iterable<State>
): BfsResult<State>? {
	val seen = starts.toMutableSet()
	val stack = starts.toMutableList()
	val back = mutableMapOf<State, State>()

	while (stack.isNotEmpty()) {
		val current = stack.removeLast()

		if (isEnd(current)) {
			val path = backtrack(current, back)
			return BfsResult(path)
		}

		for (i in next(current).reversed()) {
			if (seen.add(i)) {
				stack.add(i)
				back[i] = current
			}
		}
	}
	return null
}


public inline fun <State> dfsDist(
	start: State,
	isEnd: (State, Int) -> Boolean,
	next: (State, Int) -> Iterable<State>
): BfsResult<State>? = dfsLDist(listOf(start), isEnd, next)


public inline fun <State> dfsLDist(
	starts: Iterable<State>,
	isEnd: (State, Int) -> Boolean,
	next: (State, Int) -> Iterable<State>
): BfsResult<State>? {
	val seen = starts.map { it to 0 }.toMutableSet()
	val stack = starts.mapTo(mutableListOf()) { it to 0 }
	val back = mutableMapOf<Pair<State, Int>, Pair<State, Int>>()

	while (stack.isNotEmpty()) {
		val (current, dist) = stack.removeLast()

		if (isEnd(current, dist)) {
			val path = backtrack(current to dist, back).map { it.first }
			return BfsResult(path)
		}

		for (i in next(current, dist).reversed()) {
			if (seen.add(i to dist + 1)) {
				stack.add(i to dist + 1)
				back[i to dist + 1] = current to dist
			}
		}
	}
	return null
}

public data class DijkstraResult<out State>(val path: List<State>, val cost: Sint) : Loggable {
	val start: State get() = path.first()
	val end: State get() = path.last()
	val length: Int get() = path.size - 1

	override fun getCopyString(): String = cost.toString()

	override fun toString(): String {
		return "DijkstraResult(start=$start, end=$end, length=$length, cost=$cost)"
	}
}

public data class DijkstraResultD<out State>(val path: List<State>, val cost: Double) : Loggable {
	val start: State get() = path.first()
	val end: State get() = path.last()
	val length: Int get() = path.size - 1

	override fun getCopyString(): String = cost.toString()

	override fun toString(): String {
		return "DijkstraResult(start=$start, end=$end, length=$length, cost=$cost)"
	}
}

public inline fun <State> dijkstra(
	start: State,
	isEnd: (State) -> Boolean,
	next: (State) -> Iterable<Pair<State, Sint>>
): DijkstraResult<State>? = dijkstraL(listOf(start), isEnd, next)


public inline fun <State> dijkstraL(
	starts: Iterable<State>,
	isEnd: (State) -> Boolean,
	next: (State) -> Iterable<Pair<State, Sint>>
): DijkstraResult<State>? {
	val costs = starts.associateWith { 0.s }.toMutableMap()
	val queue = PriorityQueue<Pair<State, Sint>>(compareBy { it.second })
	queue += starts.map { it to 0.s }
	val back = mutableMapOf<State, State>()

	val progress = SearchProgress("dijkstra", "cost")
	while (queue.isNotEmpty()) {
		val (current, currentCost) = queue.poll()
		progress.tick(currentCost.l, costs.size, queue.size)
		if (costs[current] != currentCost) continue
		if (isEnd(current)) {
			val path = backtrack(current, back)
			return DijkstraResult(path, currentCost)
		}

		for ((next, cost) in next(current)) {
			val newCost = currentCost + cost
			val previousCost = costs[next]
			if (previousCost == null || newCost < previousCost) {
				costs[next] = newCost
				queue += next to newCost
				back[next] = current
			}
		}
	}

	return null
}


public inline fun <State> dijkstraY(
	start: State,
	isEnd: (State) -> Boolean,
	next: Yier<State, Pair<State, Sint>>,
): DijkstraResult<State>? = dijkstraYL(listOf(start), isEnd, next)


public inline fun <State> dijkstraYL(
	starts: Iterable<State>,
	isEnd: (State) -> Boolean,
	next: Yier<State, Pair<State, Sint>>,
): DijkstraResult<State>? {
	val costs = starts.associateWith { 0.s }.toMutableMap()
	val queue = PriorityQueue<Pair<State, Sint>>(compareBy { it.second })
	queue += starts.map { it to 0.s }
	val back = mutableMapOf<State, State>()

	val progress = SearchProgress("dijkstraY", "cost")
	while (queue.isNotEmpty()) {
		val (current, currentCost) = queue.poll()
		progress.tick(currentCost.l, costs.size, queue.size)
		if (costs[current] != currentCost) continue
		if (isEnd(current)) {
			val path = backtrack(current, back)
			return DijkstraResult(path, currentCost)
		}


		for ((next, cost) in yieldList(next, current)) {
			val newCost = currentCost + cost
			val previousCost = costs[next]
			if (previousCost == null || newCost < previousCost) {
				costs[next] = newCost
				queue += next to newCost
				back[next] = current
			}
		}
	}

	return null
}


public inline fun <State> dijkstraD(
	start: State,
	isEnd: (State) -> Boolean,
	next: (State) -> Iterable<Pair<State, Double>>
): DijkstraResultD<State>? = dijkstraLD(listOf(start), isEnd, next)

public inline fun <State> dijkstraLD(
	starts: Iterable<State>,
	isEnd: (State) -> Boolean,
	next: (State) -> Iterable<Pair<State, Double>>
): DijkstraResultD<State>? {
	val costs = starts.associateWith { 0.0 }.toMutableMap()
	val queue = PriorityQueue<Pair<State, Double>>(compareBy { it.second })
	queue += starts.map { it to 0.0 }
	val back = mutableMapOf<State, State>()

	val progress = SearchProgress("dijkstraD", "cost")
	while (queue.isNotEmpty()) {
		val (current, currentCost) = queue.poll()
		progress.tick(currentCost, costs.size, queue.size)
		if (costs[current] != currentCost) continue
		if (isEnd(current)) {
			val path = backtrack(current, back)
			return DijkstraResultD(path, currentCost)
		}

		for ((next, cost) in next(current)) {
			val newCost = currentCost + cost
			val previousCost = costs.getOrDefault(next, Double.POSITIVE_INFINITY)
			if (newCost < previousCost) {
				costs[next] = newCost
				queue += next to newCost
				back[next] = current
			}
		}
	}

	return null
}


public inline fun <State> dijkstraDist(
	start: State,
	isEnd: (State, Sint) -> Boolean,
	next: (State, Sint) -> Iterable<Pair<State, Sint>>
): DijkstraResult<State>? = dijkstraLDist(listOf(start), isEnd, next)


public inline fun <State> dijkstraLDist(
	starts: Iterable<State>,
	isEnd: (State, Sint) -> Boolean,
	next: (State, Sint) -> Iterable<Pair<State, Sint>>
): DijkstraResult<State>? {
	val costs = starts.associateWith { 0.s }.toMutableMap()
	val queue = PriorityQueue<Pair<State, Sint>>(compareBy { it.second })
	queue += starts.map { it to 0.s }
	val back = mutableMapOf<State, State>()

	val progress = SearchProgress("dijkstraDist", "cost")
	while (queue.isNotEmpty()) {
		val (current, currentCost) = queue.poll()
		progress.tick(currentCost.l, costs.size, queue.size)
		if (costs[current] != currentCost) continue
		if (isEnd(current, currentCost)) {
			val path = backtrack(current, back)
			return DijkstraResult(path, currentCost)
		}

		for ((next, cost) in next(current, currentCost)) {
			val newCost = currentCost + cost
			val previousCost = costs[next]
			if (previousCost == null || newCost < previousCost) {
				costs[next] = newCost
				queue += next to newCost
				back[next] = current
			}
		}
	}

	return null
}

public inline fun <State> dijkstraDDist(
	start: State,
	isEnd: (State, Double) -> Boolean,
	next: (State, Double) -> Iterable<Pair<State, Double>>
): DijkstraResultD<State>? = dijkstraLDDist(listOf(start), isEnd, next)


public inline fun <State> dijkstraLDDist(
	starts: Iterable<State>,
	isEnd: (State, Double) -> Boolean,
	next: (State, Double) -> Iterable<Pair<State, Double>>
): DijkstraResultD<State>? {
	val costs = starts.associateWith { 0.0 }.toMutableMap()
	val queue = PriorityQueue<Pair<State, Double>>(compareBy { it.second })
	queue += starts.map { it to 0.0 }
	val back = mutableMapOf<State, State>()

	val progress = SearchProgress("dijkstraDDist", "cost")
	while (queue.isNotEmpty()) {
		val (current, currentCost) = queue.poll()
		progress.tick(currentCost, costs.size, queue.size)
		if (costs[current] != currentCost) continue
		if (isEnd(current, currentCost)) {
			val path = backtrack(current, back)
			return DijkstraResultD(path, currentCost)
		}

		for ((next, cost) in next(current, currentCost)) {
			val newCost = currentCost + cost
			val previousCost = costs.getOrDefault(next, Double.POSITIVE_INFINITY)
			if (newCost < previousCost) {
				costs[next] = newCost
				queue += next to newCost
				back[next] = current
			}
		}
	}

	return null
}

public data class DijkstraResultAll<State>(
	val backs: Map<State, List<State>>,
	val cost: Sint,
	val counts: Map<State, Sint>,
	val startPoints: List<State>,
	val endPoints: List<State>,
	val totalCount: Sint,
) : Loggable {
	override fun getCopyString(): String = totalCount.toString()

	override fun toString(): String {
		return "DijkstraResult(cost=$cost, totalCount=$totalCount)"
	}

	/** Every state that lies on at least one cheapest path. */
	public val onPaths: Set<State> by lazy {
		val seen = endPoints.toMutableSet()
		val todo = ArrayDeque(endPoints)
		while (todo.isNotEmpty()) for (b in backs[todo.removeLast()].orEmpty()) if (seen.add(b)) todo += b
		seen
	}

	/** Number of cheapest paths from a start to each state on a path (the same numbers as [counts]). */
	public val pathsTo: Map<State, Sint> get() = counts

	/** Number of cheapest paths from each state on a path to an end. */
	public val pathsFrom: Map<State, Sint> by lazy {
		val ends = endPoints.toSet()
		val forward = mutableMapOf<State, MutableList<State>>()
		for (s in onPaths) for (b in backs[s].orEmpty()) forward.getOrPut(b) { mutableListOf() } += s
		val remaining = onPaths.associateWithTo(mutableMapOf()) { forward[it]?.size ?: 0 }
		val result = onPaths.associateWithTo(mutableMapOf()) { if (it in ends) 1.s else 0.s }
		val ready = ArrayDeque(remaining.filterValues { it == 0 }.keys)
		var processed = 0
		while (ready.isNotEmpty()) {
			val s = ready.removeLast()
			processed++
			for (b in backs[s].orEmpty()) {
				result[b] = result[b]!! + result[s]!!
				val left = remaining[b]!! - 1
				remaining[b] = left
				if (left == 0) ready += b
			}
		}
		check(processed == onPaths.size) { "Zero-cost cycle on a cheapest path: infinitely many paths" }
		result
	}

	/**
	 * How many of the cheapest paths pass through each state: `pathsTo × pathsFrom`.
	 * Summing these per position double-counts a path that visits a position in two states (e.g. turning in place);
	 * use `onPaths.map { it.first }.toSet()` when you only need which positions are used.
	 */
	public val visitCounts: Map<State, Sint> by lazy { onPaths.associateWith { counts[it]!! * pathsFrom[it]!! } }

	public fun getAllPaths(): List<List<State>> = getAllPathsSeq().toList()

	public fun getAllPathsSeq(): Sequence<List<State>> = sequence {
		withLIFOList(endPoints.map { it.g() }) { path ->
			if (path.first() in startPoints) this@sequence.yield(path)
			for (back in backs[path.first()].orEmpty()) {
				this@withLIFOList.yield(back.g() + path)
			}
		}
	}
}


// Kotlin does not support local functions in inline functions
public fun <State> ____counts(
	state: State,
	pathCounts: MutableMap<State, Sint>,
	backs: MutableMap<State, MutableList<State>>,
	starts: Set<State>,
	visiting: MutableSet<State> = mutableSetOf(),
): Sint {
	pathCounts[state]?.let { return it }
	check(visiting.add(state)) { "Zero-cost cycle through $state: infinitely many shortest paths" }
	// a start is a path by itself, and can also be reached from another start at zero cost
	val cnt = (if (state in starts) 1.s else 0.s) +
		(backs[state]?.sumOf { ____counts(it, pathCounts, backs, starts, visiting) } ?: 0.s)
	visiting.remove(state)
	pathCounts[state] = cnt
	return cnt
}

public inline fun <State> dijkstraAll(
	start: State,
	isEnd: (State) -> Boolean,
	next: (State) -> Iterable<Pair<State, Sint>>
): DijkstraResultAll<State> = dijkstraLAll(listOf(start), isEnd, next)


public inline fun <State> dijkstraLAll(
	starts: Iterable<State>,
	isEnd: (State) -> Boolean,
	next: (State) -> Iterable<Pair<State, Sint>>
): DijkstraResultAll<State> {
	val costs = starts.associateWith { 0.s }.toMutableMap()
	val queue = PriorityQueue<Pair<State, Sint>>(compareBy { it.second })
	queue += starts.map { it to 0.s }
	val backs = mutableMapOf<State, MutableList<State>>()
	var lowestCost: Sint? = null
	val endPoints = mutableListOf<State>()

	val progress = SearchProgress("dijkstraAll", "cost")
	while (queue.isNotEmpty()) {
		val (current, currentCost) = queue.poll()
		progress.tick(currentCost.l, costs.size, queue.size)
		if (costs[current] != currentCost) continue
		if (lowestCost != null && costs[current]!! > lowestCost) break
		if (isEnd(current)) {
			lowestCost = costs[current]
			endPoints.add(current)
		}

		for ((next, cost) in next(current)) {
			val newCost = currentCost + cost
			val previousCost = costs[next]
			if (previousCost == null || newCost < previousCost) {
				costs[next] = newCost
				queue += next to newCost
				// override the previous backs
				backs[next] = mutableListOf(current)
			} else if (previousCost == newCost) {
				// add to the previous backs (start nodes have none yet)
				backs.getOrPut(next) { mutableListOf() } += current
			}
		}
	}

	val pathCounts = mutableMapOf<State, Sint>()
	val startSet = starts.toSet()
	val totalCount = endPoints.sumOf { i ->
		____counts(i, pathCounts, backs, startSet)
	}

	return DijkstraResultAll(
		backs,
		lowestCost ?: -1.s,
		pathCounts,
		starts.toList(),
		endPoints,
		totalCount,
	)
}


public inline fun <State> dijkstraYAll(
	start: State,
	isEnd: (State) -> Boolean,
	next: Yier<State, Pair<State, Sint>>
): DijkstraResultAll<State> = dijkstraYLAll(listOf(start), isEnd, next)


public inline fun <State> dijkstraYLAll(
	starts: Iterable<State>,
	isEnd: (State) -> Boolean,
	next: Yier<State, Pair<State, Sint>>
): DijkstraResultAll<State> {
	val costs = starts.associateWith { 0.s }.toMutableMap()
	val queue = PriorityQueue<Pair<State, Sint>>(compareBy { it.second })
	queue += starts.map { it to 0.s }
	val backs = mutableMapOf<State, MutableList<State>>()
	var lowestCost: Sint? = null
	val endPoints = mutableListOf<State>()

	val progress = SearchProgress("dijkstraYAll", "cost")
	while (queue.isNotEmpty()) {
		val (current, currentCost) = queue.poll()
		progress.tick(currentCost.l, costs.size, queue.size)
		if (costs[current] != currentCost) continue
		if (lowestCost != null && costs[current]!! > lowestCost) break
		if (isEnd(current)) {
			lowestCost = costs[current]
			endPoints.add(current)
		}

		for ((next, cost) in yieldList(next, current)) {
			val newCost = currentCost + cost
			val previousCost = costs[next]
			if (previousCost == null || newCost < previousCost) {
				costs[next] = newCost
				queue += next to newCost
				// override the previous backs
				backs[next] = mutableListOf(current)
			} else if (previousCost == newCost) {
				// add to the previous backs (start nodes have none yet)
				backs.getOrPut(next) { mutableListOf() } += current
			}
		}
	}

	val pathCounts = mutableMapOf<State, Sint>()
	val startSet = starts.toSet()
	val totalCount = endPoints.sumOf { i ->
		____counts(i, pathCounts, backs, startSet)
	}

	return DijkstraResultAll(
		backs,
		lowestCost ?: -1.s,
		pathCounts,
		starts.toList(),
		endPoints,
		totalCount,
	)
}


public inline fun <State> floodFill(start: State, next: (State) -> Iterable<State>): Set<State> = floodFillL(listOf(start), next)

public inline fun <State> floodFillL(starts: Iterable<State>, next: (State) -> Iterable<State>): Set<State> {
	val stack = starts.toMutableList()
	val visited = mutableSetOf<State>()

	val progress = SearchProgress("floodFill", "")
	while (stack.isNotEmpty()) {
		val current = stack.removeLast()
		progress.tick(visited.size, stack.size)
		if (!visited.add(current)) {
			continue
		}
		stack += next(current)
	}

	return visited
}


public inline fun <State> floodFillY(start: State, next: Yr<State>): Set<State> = floodFillYL(listOf(start), next)

public inline fun <State> floodFillYL(starts: Iterable<State>, next: Yr<State>): Set<State> {
	val visited = mutableSetOf<State>()

	withFIFOList(starts) { current ->
		if (current in visited) return@withFIFOList
		visited += current
		next(current)
	}

	return visited
}

@JvmName("bfsSuffix")
public inline fun <State> State.bfsOld(isEnd: (State) -> Boolean, next: (State) -> Iterable<State>): Res<State> = bfsOld(this, isEnd, next)

@JvmName("bfsLSuffix")
public inline fun <State> Iterable<State>.bfsLOld(isEnd: (State) -> Boolean, next: (State) -> Iterable<State>): Res<State> = bfsLOld(this, isEnd, next)

@JvmName("bfsDistSuffix")
public inline fun <State> State.bfsDistOld(isEnd: (State, Int) -> Boolean, next: (State, Int) -> Iterable<State>): Res<State> = bfsDistOld(this, isEnd, next)

@JvmName("bfsLDistSuffix")
public inline fun <State> Iterable<State>.bfsLDistOld(isEnd: (State, Int) -> Boolean, next: (State, Int) -> Iterable<State>): Res<State> = bfsLDistOld(this, isEnd, next)

@JvmName("bfsPathSuffix")
public inline fun <State> State.bfs(isEnd: (State) -> Boolean, next: (State) -> Iterable<State>): BfsResult<State>? =
	bfs(this, isEnd, next)

@JvmName("bfsLPathSuffix")
public inline fun <State> Iterable<State>.bfsL(isEnd: (State) -> Boolean, next: (State) -> Iterable<State>): BfsResult<State>? = bfsL(this, isEnd, next)

@JvmName("bfsPathDistSuffix")
public inline fun <State> State.bfsDist(isEnd: (State, Int) -> Boolean, next: (State, Int) -> Iterable<State>): BfsResult<State>? = bfsDist(this, isEnd, next)

@JvmName("bfsLPathDistSuffix")
public inline fun <State> Iterable<State>.bfsLDist(isEnd: (State, Int) -> Boolean, next: (State, Int) -> Iterable<State>): BfsResult<State>? = bfsLDist(this, isEnd, next)

@JvmName("dfsSuffix")
public inline fun <State> State.dfsOld(isEnd: (State) -> Boolean, next: (State) -> Iterable<State>): Res<State> = dfsOld(this, isEnd, next)

@JvmName("dfsLSuffix")
public inline fun <State> Iterable<State>.dfsLOld(isEnd: (State) -> Boolean, next: (State) -> Iterable<State>): Res<State> = dfsLOld(this, isEnd, next)

@JvmName("dfsDistSuffix")
public inline fun <State> State.dfsDistOld(isEnd: (State, Int) -> Boolean, next: (State, Int) -> Iterable<State>): Res<State> = dfsDistOld(this, isEnd, next)

@JvmName("dfsLDistSuffix")
public inline fun <State> Iterable<State>.dfsLDistOld(isEnd: (State, Int) -> Boolean, next: (State, Int) -> Iterable<State>): Res<State> = dfsLDistOld(this, isEnd, next)

@JvmName("dfsPathSuffix")
public inline fun <State> State.dfs(isEnd: (State) -> Boolean, next: (State) -> Iterable<State>): BfsResult<State>? =
	dfs(this, isEnd, next)

@JvmName("dfsLPathSuffix")
public inline fun <State> Iterable<State>.dfsL(isEnd: (State) -> Boolean, next: (State) -> Iterable<State>): BfsResult<State>? = dfsL(this, isEnd, next)

@JvmName("dfsPathDistSuffix")
public inline fun <State> State.dfsDist(isEnd: (State, Int) -> Boolean, next: (State, Int) -> Iterable<State>): BfsResult<State>? = dfsDist(this, isEnd, next)

@JvmName("dfsLPathDistSuffix")
public inline fun <State> Iterable<State>.dfsLDist(isEnd: (State, Int) -> Boolean, next: (State, Int) -> Iterable<State>): BfsResult<State>? = dfsLDist(this, isEnd, next)

@JvmName("dijkstraSuffix")
public inline fun <State> State.dijkstra(isEnd: (State) -> Boolean, next: (State) -> Iterable<Pair<State, Sint>>): DijkstraResult<State>? = dijkstra(this, isEnd, next)

@JvmName("dijkstraLSuffix")
public inline fun <State> Iterable<State>.dijkstraL(isEnd: (State) -> Boolean, next: (State) -> Iterable<Pair<State, Sint>>): DijkstraResult<State>? = dijkstraL(this, isEnd, next)

@JvmName("dijkstraDistSuffix")
public inline fun <State> State.dijkstraDist(isEnd: (State, Sint) -> Boolean, next: (State, Sint) -> Iterable<Pair<State, Sint>>): DijkstraResult<State>? = dijkstraDist(this, isEnd, next)

@JvmName("dijkstraLDistSuffix")
public inline fun <State> Iterable<State>.dijkstraLDist(isEnd: (State, Sint) -> Boolean, next: (State, Sint) -> Iterable<Pair<State, Sint>>): DijkstraResult<State>? = dijkstraLDist(this, isEnd, next)

@JvmName("dijkstraDSuffix")
public inline fun <State> State.dijkstraD(isEnd: (State) -> Boolean, next: (State) -> Iterable<Pair<State, Double>>): DijkstraResultD<State>? = dijkstraD(this, isEnd, next)

@JvmName("dijkstraLDSuffix")
public inline fun <State> Iterable<State>.dijkstraLD(isEnd: (State) -> Boolean, next: (State) -> Iterable<Pair<State, Double>>): DijkstraResultD<State>? = dijkstraLD(this, isEnd, next)

@JvmName("dijkstraDDistSuffix")
public inline fun <State> State.dijkstraDDist(isEnd: (State, Double) -> Boolean, next: (State, Double) -> Iterable<Pair<State, Double>>): DijkstraResultD<State>? = dijkstraDDist(this, isEnd, next)

@JvmName("dijkstraLDDistSuffix")
public inline fun <State> Iterable<State>.dijkstraLDDist(isEnd: (State, Double) -> Boolean, next: (State, Double) -> Iterable<Pair<State, Double>>): DijkstraResultD<State>? = dijkstraLDDist(this, isEnd, next)

@JvmName("dijkstraAllSuffix")
public inline fun <State> State.dijkstraAll(isEnd: (State) -> Boolean, next: (State) -> Iterable<Pair<State, Sint>>): DijkstraResultAll<State> = dijkstraAll(this, isEnd, next)

@JvmName("dijkstraAllLSuffix")
public inline fun <State> Iterable<State>.dijkstraLAll(isEnd: (State) -> Boolean, next: (State) -> Iterable<Pair<State, Sint>>): DijkstraResultAll<State> = dijkstraLAll(this, isEnd, next)

@JvmName("floodFillSuffix")
public inline fun <State> State.floodFill(next: (State) -> Iterable<State>): Set<State> = floodFill(this, next)

@JvmName("floodFillLSuffix")
public inline fun <State> Iterable<State>.floodFillL(next: (State) -> Iterable<State>): Set<State> = floodFillL(this, next)


public data class PathingIdea<State>(
	public val starts: Iterable<State>,
	public val endCheck: (State) -> Boolean,
)

public infix fun <State> State.pathTo(end: State): PathingIdea<State> = PathingIdea(listOf(this)) { it == end }
public infix fun <State> Iterable<State>.pathTo(end: State): PathingIdea<State> = PathingIdea(this) { it == end }
public infix fun <State> State.pathTo(isEnd: (State) -> Boolean): PathingIdea<State> = PathingIdea(listOf(this), isEnd)
public infix fun <State> Iterable<State>.pathTo(isEnd: (State) -> Boolean): PathingIdea<State> = PathingIdea(this, isEnd)


public inline infix fun <State> PathingIdea<State>.bfs(next: (State) -> Iterable<State>): BfsResult<State>? = bfsL(starts, endCheck, next)
public inline infix fun <State> PathingIdea<State>.dfs(next: (State) -> Iterable<State>): BfsResult<State>? = dfsL(starts, endCheck, next)
public inline infix fun <State> PathingIdea<State>.dijkstra(next: (State) -> Iterable<Pair<State, Sint>>): DijkstraResult<State>? = dijkstraL(starts, endCheck, next)
public inline infix fun <State> PathingIdea<State>.dijkstraY(next: Yier<State, Pair<State, Sint>>): DijkstraResult<State>? = dijkstraYL(starts, endCheck, next)
public inline infix fun <State> PathingIdea<State>.dijkstraD(next: (State) -> Iterable<Pair<State, Double>>): DijkstraResultD<State>? = dijkstraLD(starts, endCheck, next)
public inline infix fun <State> PathingIdea<State>.dijkstraAll(next: (State) -> Iterable<Pair<State, Sint>>): DijkstraResultAll<State> = dijkstraLAll(starts, endCheck, next)
public inline infix fun <State> PathingIdea<State>.dijkstraYAll(next: Yier<State, Pair<State, Sint>>): DijkstraResultAll<State> = dijkstraYLAll(starts, endCheck, next)

// --- A*: Dijkstra guided by an estimate of the remaining cost ---
// Use when a correct search is just too big, like moving many robots at once (2026 d10). The estimate must never
// overestimate the real remaining cost (e.g. the largest of the robots' own distances, from bfsDistancesL(targets)),
// or the answer may not be the cheapest. `.cost` is the real cost and `.length` the number of steps, as for dijkstra.

@PublishedApi
internal class AStarEntry<State>(val state: State, val cost: Sint, val priority: Sint)

public inline fun <State> aStar(
	start: State,
	isEnd: (State) -> Boolean,
	estimate: (State) -> Sint,
	next: (State) -> Iterable<Pair<State, Sint>>
): DijkstraResult<State>? = aStarL(listOf(start), isEnd, estimate, next)

public inline fun <State> aStarL(
	starts: Iterable<State>,
	isEnd: (State) -> Boolean,
	estimate: (State) -> Sint,
	next: (State) -> Iterable<Pair<State, Sint>>
): DijkstraResult<State>? {
	val costs = starts.associateWith { 0.s }.toMutableMap()
	val queue = PriorityQueue<AStarEntry<State>>(compareBy { it.priority })
	for (s in starts) queue += AStarEntry(s, 0.s, estimate(s))
	val back = mutableMapOf<State, State>()

	val progress = SearchProgress("aStar", "estimate")
	while (queue.isNotEmpty()) {
		val e = queue.poll()
		progress.tick(e.priority.l, costs.size, queue.size)
		val current = e.state
		if (costs[current] != e.cost) continue
		if (isEnd(current)) return DijkstraResult(backtrack(current, back), e.cost)

		for ((n, step) in next(current)) {
			val newCost = e.cost + step
			val previousCost = costs[n]
			if (previousCost == null || newCost < previousCost) {
				costs[n] = newCost
				queue += AStarEntry(n, newCost, newCost + estimate(n))
				back[n] = current
			}
		}
	}
	return null
}

/** [aStar] where every step costs 1, so `next` returns plain states, like bfs. */
public inline fun <State> aStarUnit(
	start: State,
	isEnd: (State) -> Boolean,
	estimate: (State) -> Sint,
	next: (State) -> Iterable<State>
): DijkstraResult<State>? = aStarL(listOf(start), isEnd, estimate) { s -> next(s).map { it to 1.s } }

public inline fun <State> aStarUnitL(
	starts: Iterable<State>,
	isEnd: (State) -> Boolean,
	estimate: (State) -> Sint,
	next: (State) -> Iterable<State>
): DijkstraResult<State>? = aStarL(starts, isEnd, estimate) { s -> next(s).map { it to 1.s } }
