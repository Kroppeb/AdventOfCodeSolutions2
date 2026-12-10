package me.kroppeb.aoc.helpers.graph

import me.kroppeb.aoc.helpers.UPair
import me.kroppeb.aoc.helpers.sint.Sint
import me.kroppeb.aoc.helpers.sint.s
import me.kroppeb.aoc.helpers.toU

/**
 * An undirected graph you can change while solving: both directions of an edge are kept in sync for you.
 * Edges carry a Sint weight (1 unless given). Works with the pathing helpers via [neighbours],
 * e.g. `bfs(a, { it == b }) { g.neighbours(it) }`, or convert with [toCGraph] for `roi`, `allPairsShortestPath`, ….
 */
public class MutableUGraph<T> {
	private val adj = LinkedHashMap<T, LinkedHashMap<T, Sint>>()

	public val nodes: Set<T> get() = adj.keys
	public val size: Int get() = adj.size

	/** Every edge once, as an unordered pair. */
	public val edges: Set<UPair<T>>
		get() = adj.flatMapTo(LinkedHashSet()) { (a, ns) -> ns.keys.map { a toU it } }

	public val edgeCount: Int get() = edges.size

	/** Adds a node without edges. Returns false if it was already there. */
	public fun add(node: T): Boolean {
		if (node in adj) return false
		adj[node] = LinkedHashMap()
		return true
	}

	/** Connects [a] and [b] (adding them if needed), replacing any existing weight. Returns whether the edge is new. */
	public fun connect(a: T, b: T, weight: Sint = 1.s): Boolean {
		val new = adj.getOrPut(a) { LinkedHashMap() }.put(b, weight) == null
		adj.getOrPut(b) { LinkedHashMap() }[a] = weight
		return new
	}

	public fun connect(a: T, b: T, weight: Int): Boolean = connect(a, b, weight.s)
	public fun connect(edge: UPair<T>, weight: Sint = 1.s): Boolean = connect(edge.first, edge.second, weight)

	/** Removes the edge between [a] and [b]; the nodes stay. Returns whether there was one. */
	public fun disconnect(a: T, b: T): Boolean {
		val had = adj[a]?.remove(b) != null
		adj[b]?.remove(a)
		return had
	}

	public fun disconnect(edge: UPair<T>): Boolean = disconnect(edge.first, edge.second)

	/** Removes [node] and all its edges. Returns whether it was there. */
	public fun remove(node: T): Boolean {
		val ns = adj.remove(node) ?: return false
		for (n in ns.keys) adj[n]?.remove(node)
		return true
	}

	public operator fun contains(node: T): Boolean = node in adj
	public operator fun contains(edge: UPair<T>): Boolean = adjacent(edge.first, edge.second)
	public fun adjacent(a: T, b: T): Boolean = adj[a]?.containsKey(b) == true

	/** Neighbours of [a]; empty for an unknown node. A live view: copy it (`.toList()`) before changing the graph in a loop over it. */
	public fun neighbours(a: T): Set<T> = adj[a]?.keys ?: emptySet()

	/** Neighbours with edge weights, for `dijkstra { g.weighted(it) }`. */
	public fun weighted(a: T): List<Pair<T, Sint>> = adj[a]?.map { (k, v) -> k to v } ?: emptyList()

	public fun weight(a: T, b: T): Sint? = adj[a]?.get(b)
	public fun degree(a: T): Int = adj[a]?.size ?: 0

	/** The connected component containing [a], including [a]. */
	public fun componentOf(a: T): Set<T> = if (a in adj) floodFill(a) { neighbours(it) } else emptySet()

	/** All connected components; isolated nodes are components of their own. */
	public fun components(): List<Set<T>> {
		val seen = mutableSetOf<T>()
		val out = mutableListOf<Set<T>>()
		for (n in adj.keys) if (n !in seen) {
			val c = componentOf(n)
			seen += c
			out += c
		}
		return out
	}

	public fun copy(): MutableUGraph<T> {
		val g = MutableUGraph<T>()
		for ((a, ns) in adj) {
			g.add(a)
			for ((b, w) in ns) g.connect(a, b, w)
		}
		return g
	}

	/** A snapshot as an (immutable) CGraph, with each edge in both directions. */
	public fun toCGraph(): CGraph<T> = CGraph(adj.mapValues { (_, ns) -> ns.toMap() })

	override fun toString(): String = "MutableUGraph(${adj.size} nodes, $edgeCount edges)"
}

public fun <T> Iterable<UPair<T>>.toMutableUGraph(): MutableUGraph<T> =
	MutableUGraph<T>().also { g -> forEach { g.connect(it) } }

@JvmName("pairsToMutableUGraph")
public fun <T> Iterable<Pair<T, T>>.toMutableUGraph(): MutableUGraph<T> =
	MutableUGraph<T>().also { g -> forEach { (a, b) -> g.connect(a, b) } }

/** Builds a graph from `a to listOf(b, c)` style adjacency, e.g. a parsed `"a: b c"` input. */
@JvmName("adjacencyToMutableUGraph")
public fun <T> Map<T, Iterable<T>>.toMutableUGraph(): MutableUGraph<T> =
	MutableUGraph<T>().also { g -> for ((a, bs) in this) { g.add(a); for (b in bs) g.connect(a, b) } }
