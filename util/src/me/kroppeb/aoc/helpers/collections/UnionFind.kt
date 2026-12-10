package me.kroppeb.aoc.helpers.collections

/**
 * Disjoint sets over [T]. An empty one needs its type: `UnionFind<Point>()`, or start from items: `points.uf()`.
 * Items are registered on first use, so joining unseen items is fine.
 */
class UnionFind<T>() {
	constructor(p0: Iterable<T>) : this() {
		p0.forEach(this::reg)
	}

	val parents = mutableMapOf<T, Element<T>>()

	/** Number of groups. */
	val size: Int
		get() = getAllRoots().size

	fun reg(a: T) {
		parents.computeIfAbsent(a) { Element(0, null, it) }
	}

	fun getRoot(a: T): Element<T> {
		val parent = parents.getOrPut(a) { Element(0, null, a) }
		return parent.getRoot()
	}

	fun areJoined(a: T, b: T) = getRoot(a) === getRoot(b)

	/** Returns whether this merged two groups (false when they were already joined). */
	fun join(a: T, b: T): Boolean {
		val pa = getRoot(a)
		val pb = getRoot(b)
		if (pa === pb) return false
		when {
			pa.rank < pb.rank -> pa.parent = pb
			pa.rank > pb.rank -> pb.parent = pa
			else -> {
				pa.parent = pb
				pb.rank += 1
			}
		}
		val root = pa.getRoot()
		root.count = pa.count + pb.count
		return true
	}

	/** Size of the group containing [a]. */
	fun sizeOf(a: T): Int = getRoot(a).count

	fun getAllRoots(): List<T> = this.parents.entries.filter { it.value.parent == null }.map { it.key }

	fun getAllGroups(): Map<Element<T>, List<T>> = this.parents.keys.groupBy { this.getRoot(it) }

	/** Every group as a set of its items. */
	fun groups(): List<Set<T>> = getAllGroups().values.map { it.toSet() }

	/** The items in the same group as [a], including [a]. */
	fun groupOf(a: T): Set<T> {
		val root = getRoot(a)
		return parents.keys.filterTo(mutableSetOf()) { getRoot(it) === root }
	}

	class Element<T>(var rank: Int, var parent: Element<T>?, var item: T) {
		/** Group size; only meaningful on a root. */
		var count: Int = 1

		fun getRoot(): Element<T> = parent?.getRoot()?.also { parent = it } ?: this
	}
}

fun <T> Iterable<T>.uf(): UnionFind<T> = UnionFind(this)
