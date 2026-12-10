package me.kroppeb.aoc.helpers.graph

import me.kroppeb.aoc.helpers.sint.Sint
import me.kroppeb.aoc.helpers.sint.s
import java.util.*

/**
 * Distance from [start] to every reachable state, in BFS order (the map iterates nearest first).
 * With [maxDist], states further away are not explored. Without it, an infinite graph never finishes.
 */
public inline fun <State> bfsDistances(start: State, maxDist: Sint? = null, next: (State) -> Iterable<State>): Map<State, Sint> =
	bfsDistancesL(listOf(start), maxDist, next)

/** Multi-source [bfsDistances]: distance to the nearest of [starts]. */
public inline fun <State> bfsDistancesL(starts: Iterable<State>, maxDist: Sint? = null, next: (State) -> Iterable<State>): Map<State, Sint> {
	val dist = LinkedHashMap<State, Sint>()
	var frontier = starts.distinct()
	for (s in frontier) dist[s] = 0.s
	var d = 0.s
	val progress = SearchProgress("bfsDistances", "dist")
	while (frontier.isNotEmpty() && (maxDist == null || d < maxDist)) {
		d += 1.s
		val nextFrontier = mutableListOf<State>()
		for (s in frontier) for (n in next(s)) {
		progress.tick(d.l, dist.size, frontier.size)
			if (n !in dist) {
				dist[n] = d
				nextFrontier += n
			}
		}
		frontier = nextFrontier
	}
	return dist
}

/**
 * BFS frontiers, lazily: element d holds the states first reached at distance d (element 0 is the starts).
 * Ends when nothing new is reachable, so on an infinite graph use `take(n)` or [bfsLayer].
 * Each element is computed on demand; iterating the sequence twice reruns the search.
 */
public fun <State> bfsLayers(start: State, next: (State) -> Iterable<State>): Sequence<Set<State>> =
	bfsLayersL(listOf(start), next)

public fun <State> bfsLayersL(starts: Iterable<State>, next: (State) -> Iterable<State>): Sequence<Set<State>> = sequence {
	val seen = starts.toMutableSet()
	var layer: Set<State> = seen.toSet()
	while (layer.isNotEmpty()) {
		yield(layer)
		val nextLayer = mutableSetOf<State>()
		for (s in layer) for (n in next(s)) if (seen.add(n)) nextLayer += n
		layer = nextLayer
	}
}

/** The states first reached at exactly [dist] steps (empty if the search runs out before that). */
public fun <State> bfsLayer(start: State, dist: Int, next: (State) -> Iterable<State>): Set<State> =
	bfsLayers(start, next).elementAtOrElse(dist) { emptySet() }

public fun <State> bfsLayer(start: State, dist: Sint, next: (State) -> Iterable<State>): Set<State> =
	bfsLayer(start, dist.i, next)

public fun <State> bfsLayerL(starts: Iterable<State>, dist: Int, next: (State) -> Iterable<State>): Set<State> =
	bfsLayersL(starts, next).elementAtOrElse(dist) { emptySet() }

/** Cheapest cost from [start] to every reachable state, cheapest first. Costs must not be negative. */
public inline fun <State> dijkstraDistances(start: State, maxCost: Sint? = null, next: (State) -> Iterable<Pair<State, Sint>>): Map<State, Sint> =
	dijkstraDistancesL(listOf(start), maxCost, next)

/** Multi-source [dijkstraDistances]: cost to the cheapest of [starts]. */
public inline fun <State> dijkstraDistancesL(starts: Iterable<State>, maxCost: Sint? = null, next: (State) -> Iterable<Pair<State, Sint>>): Map<State, Sint> {
	val best = mutableMapOf<State, Sint>()
	val done = LinkedHashMap<State, Sint>()
	val queue = PriorityQueue<Pair<State, Sint>>(compareBy { it.second })
	for (s in starts) {
		best[s] = 0.s
		queue += s to 0.s
	}
	val progress = SearchProgress("dijkstraDistances", "cost")
	while (queue.isNotEmpty()) {
		val (current, cost) = queue.poll()
		progress.tick(cost.l, best.size, queue.size)
		if (current in done || best[current] != cost) continue
		done[current] = cost
		for ((n, step) in next(current)) {
			val newCost = cost + step
			if (maxCost != null && newCost > maxCost) continue
			val previous = best[n]
			if (previous == null || newCost < previous) {
				best[n] = newCost
				queue += n to newCost
			}
		}
	}
	return done
}

@JvmName("bfsDistancesSuffix")
public inline fun <State> State.bfsDistances(maxDist: Sint? = null, next: (State) -> Iterable<State>): Map<State, Sint> =
	bfsDistancesL(listOf(this), maxDist, next)

@JvmName("bfsDistancesLSuffix")
public inline fun <State> Iterable<State>.bfsDistancesL(maxDist: Sint? = null, next: (State) -> Iterable<State>): Map<State, Sint> =
	bfsDistancesL(this, maxDist, next)

@JvmName("bfsLayersSuffix")
public fun <State> State.bfsLayers(next: (State) -> Iterable<State>): Sequence<Set<State>> = bfsLayersL(listOf(this), next)

@JvmName("bfsLayerSuffix")
public fun <State> State.bfsLayer(dist: Int, next: (State) -> Iterable<State>): Set<State> = bfsLayer(this, dist, next)

@JvmName("dijkstraDistancesSuffix")
public inline fun <State> State.dijkstraDistances(maxCost: Sint? = null, next: (State) -> Iterable<Pair<State, Sint>>): Map<State, Sint> =
	dijkstraDistancesL(listOf(this), maxCost, next)

/** Cheapest cost from [start] to every reachable node, using the edge weights. */
public fun <T> CGraph<T>.distancesFrom(start: T): Map<T, Sint> =
	dijkstraDistances(start) { neighbours[it].orEmpty().entries.map { (k, v) -> k to v } }

/** Like [distancesFrom], but counting edges instead of summing weights. */
public fun <T> CGraph<T>.hopsFrom(start: T): Map<T, Sint> =
	bfsDistances(start) { neighbours[it].orEmpty().keys }
