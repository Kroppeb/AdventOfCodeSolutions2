package me.kroppeb.aoc.helpers

import me.kroppeb.aoc.helpers.collections.list.HetN
import me.kroppeb.aoc.helpers.sint.*
import kotlin.math.abs

public inline fun loop(block: (Int) -> Unit): Nothing {
	var i = 0
	while (true) {
		block(i++)
	}
}

public fun block(b: () -> Unit): Unit = b()

public fun hammingDistance(a: Collection<*>, b: Collection<*>): Int =
	a.zip(b) { a1, b1 -> (a1 != b1) }.count { it } + abs(a.size - b.size)

public fun editDistance(a: Iterable<*>, b: Iterable<*>): Int {
	val al = (a as? List<*>) ?: a.toList()
	val bl = (b as? List<*>) ?: b.toList()
	val n = al.size
	val m = bl.size
	val dp = List(n + 1) { arrayOfNulls<Int>(m + 1) }
	dp[n][m] = 0




	fun aux(i: Int, j: Int): Int {

		dp[i][j]?.let { return it }

		when {
			i == n -> dp[i][j] = 1 + aux(i, j + 1)
			j == m -> dp[i][j] = 1 + aux(i + 1, j)
			else -> {
				dp[i][j] = min((al[i] != bl[j]).toInt() + aux(i + 1, j + 1), 1 + aux(i + 1, j), 1 + aux(i, j + 1))
			}
		}
		return dp[i][j]!!
	}

	return aux(0, 0)
}

public fun Boolean.toInt(): Int = if (this) 1 else 0

public fun <C : Comparable<C>> min(first: C, vararg elements: C): C = elements.minOrNull()?.let { if (it < first) it else first }
	?: first

public fun <C : Comparable<C>> max(first: C, vararg elements: C): C = elements.maxOrNull()?.let { if (it > first) it else first }
	?: first

public fun len(lst: Collection<*>): Int = lst.size

// region binary search
public inline fun <T> List<T>.bsLast(lower: Int = 0, upper: Int = this.lastIndex, predicate: (T) -> Boolean): T {
	if (!predicate(this[lower]))
		error("predicate fails on first element")
	if (predicate(this[upper]))
		return this[upper]

	var low = lower
	var high = upper
	while (high > low + 1) {
		val mid = (low + high) / 2
		if (predicate(this[mid]))
			low = mid
		else
			high = mid
	}
	return this[low]
}

public inline fun <T> List<T>.bsFirst(lower: Int = 0, upper: Int = this.lastIndex, predicate: (T) -> Boolean): T {
	if (!predicate(this[upper]))
		error("predicate fails on last element")
	if (predicate(this[lower]))
		return this[lower]

	var low = lower
	var high = upper
	while (high > low + 1) {
		val mid = (low + high) / 2
		if (predicate(this[mid]))
			high = mid
		else
			low = mid
	}
	return this[high]
}

public inline fun bsLastI(lower: Int? = null, upper: Int? = null, predicate: (Int) -> Boolean): Int {
	var low: Int = lower ?: 0
	if (lower == null) {
		if (!predicate(0)) {
			low = -1
			while (!predicate(low)) {
				low = (low shl 2)
				// overflow
				if (low == 0)
					if (predicate(Int.MIN_VALUE))
						low = Int.MIN_VALUE
					else
						error("predicate isn't true for min int")
			}
		} else if (!predicate(low))
			error("predicate fails on low")
	}

	var high: Int = upper ?: 1
	if (upper == null) {
		while (predicate(high)) {
			high = (high shl 2)
			// overflow
			if (high == 0)
				if (!predicate(Int.MAX_VALUE))
					high = Int.MAX_VALUE
				else
					error("predicate is even true for max int")
		}
	}

	// an explicit lower bound must satisfy the predicate, or there is no answer
	if (lower != null && !predicate(low))
		error("predicate fails on lower bound $low")
	if (predicate(high))
		return high

	// invariant: predicate(low) is true, predicate(high) is false
	while (high > low + 1) {
		val mid = floorAverage(low, high)
		if (predicate(mid))
			low = mid
		else
			high = mid
	}
	return low
}

public inline fun bsFirstI(lower: Int? = null, upper: Int? = null, predicate: (Int) -> Boolean): Int {
	var low: Int = lower ?: 0
	if (lower == null) {
		if (predicate(0)) {
			low = -1
			while (predicate(low)) {
				low = (low shl 2)
				// overflow
				if (low == 0)
					if (!predicate(Int.MIN_VALUE))
						low = Int.MIN_VALUE
					else
						error("predicate is even true for min int")
			}
		} else if (predicate(low))
			error("predicate succeeds on low")
	} else if (predicate(low)) {
		return low
	}

	var high: Int = upper ?: 1
	if (upper == null) {
		while (!predicate(high)) {
			high = (high shl 2)
			// overflow
			if (high == 0)
				if (predicate(Int.MAX_VALUE))
					high = Int.MAX_VALUE
				else
					error("predicate isn't even true for max int")
		}
	}

	if (!predicate(high))
		error("predicate fails on high")

	// invariant: predicate(low) is false, predicate(high) is true
	while (high > low + 1) {
		val mid = floorAverage(low, high)
		if (predicate(mid))
			high = mid
		else
			low = mid
	}
	return high
}

public inline fun bsLastL(lower: Long? = null, upper: Long? = null, predicate: (Long) -> Boolean): Long {
	var low: Long = lower ?: 0
	if (lower == null)
		if (!predicate(0)) {
			low = -1
			while (!predicate(low)) {
				low = (low shl 2)
				// overflow
				if (low == 0L)
					if (predicate(Long.MIN_VALUE))
						low = Long.MIN_VALUE
					else
						error("predicate isn't true for min long")
			}
		} else if (!predicate(low))
			error("predicate fails on low")

	var high: Long = upper ?: 1
	if (upper == null)
		while (predicate(high)) {
			high = (high shl 2)
			// overflow
			if (high == 0L)
				if (!predicate(Long.MAX_VALUE))
					high = Long.MAX_VALUE
				else
					error("predicate is even true for max long")
		}

	// an explicit lower bound must satisfy the predicate, or there is no answer
	if (lower != null && !predicate(low))
		error("predicate fails on lower bound $low")
	if (predicate(high))
		return high

	// invariant: predicate(low) is true, predicate(high) is false
	while (high > low + 1) {
		val mid = floorAverage(low, high)
		if (predicate(mid))
			low = mid
		else
			high = mid
	}
	return low
}

public inline fun bsFirstL(lower: Long? = null, upper: Long? = null, predicate: (Long) -> Boolean): Long {
	var low: Long = lower ?: 0
	if (lower == null) {
		if (predicate(0)) {
			low = -1
			while (predicate(low)) {
				low = (low shl 2)
				// overflow
				if (low == 0L)
					if (!predicate(Long.MIN_VALUE))
						low = Long.MIN_VALUE
					else
						error("predicate is even true for min long")
			}
		} else if (predicate(low))
			error("predicate succeeds on low")
	} else if (predicate(low)) {
		return low
	}

	var high: Long = upper ?: 1
	if (upper == null)
		while (!predicate(high)) {
			high = (high shl 2)
			// overflow
			if (high == 0L)
				if (predicate(Long.MAX_VALUE))
					high = Long.MAX_VALUE
				else
					error("predicate isn't even true for max long")
		}
	else if (!predicate(high))
		error("predicate fails on high")

	// invariant: predicate(low) is false, predicate(high) is true
	while (high > low + 1) {
		val mid = floorAverage(low, high)
		if (predicate(mid))
			high = mid
		else
			low = mid
	}
	return high
}


public fun bsLast(lower: Sint? = null, upper: Sint? = null, predicate: (Sint) -> Boolean): Sint {
	var low: Sint = lower ?: 0.s
	if (lower == null) {
		if (!predicate(0.s)) {
			low = -1.s
			while (!predicate(low)) {
				low = (low shl 2)
				// overflow
				if (low == 0.s)
					if (predicate(Sint.MIN_VALUE))
						low = Sint.MIN_VALUE
					else
						error("predicate isn't true for min int")
			}
		} else if (!predicate(low))
			error("predicate fails on low")
	}

	var high: Sint = upper ?: 1.s
	if (upper == null) {
		while (predicate(high)) {
			high = (high shl 2)
			// overflow
			if (high == 0.s)
				if (!predicate(Sint.MAX_VALUE))
					high = Sint.MAX_VALUE
				else
					error("predicate is even true for max int")
		}
	}

	// an explicit lower bound must satisfy the predicate, or there is no answer
	if (lower != null && !predicate(low))
		error("predicate fails on lower bound $low")
	if (predicate(high))
		return high

	// invariant: predicate(low) is true, predicate(high) is false
	while (high > low + 1) {
		val mid = floorAverage(low, high)
		if (predicate(mid))
			low = mid
		else
			high = mid
	}
	return low
}

public inline fun bsFirst(lower: Sint? = null, upper: Sint? = null, predicate: (Sint) -> Boolean): Sint {
	var low: Sint = lower ?: 0.s
	if (lower == null) {
		if (predicate(0.s)) {
			low = -1.s
			while (predicate(low)) {
				low = (low shl 2)
				// overflow
				if (low == 0.s)
					if (!predicate(Sint.MIN_VALUE))
						low = Sint.MIN_VALUE
					else
						error("predicate is even true for min int")
			}
		} else if (predicate(low))
			error("predicate succeeds on low")
	} else if (predicate(low)) {
		// When lower bound is provided and predicate is true at lower, return lower
		return low
	}

	var high: Sint = upper ?: 1.s
	if (upper == null) {
		while (!predicate(high)) {
			high = (high shl 2)
			// overflow
			if (high == 0.s)
				if (predicate(Sint.MAX_VALUE))
					high = Sint.MAX_VALUE
				else
					error("predicate isn't even true for max int")
		}
	}

	if (!predicate(high))
		error("predicate fails on high")


	// invariant: predicate(low) is false, predicate(high) is true
	while (high > low + 1) {
		val mid = floorAverage(low, high)
		if (predicate(mid))
			high = mid
		else
			low = mid
	}
	return high
}
// endregion

public operator fun Int.rem(range: IntRange): Int = range.first + (this - range.first mod range.last - range.first + 1)
public infix fun Int.mod(base: IntRange): Int = this % base

public operator fun Long.rem(range: LongRange): Long = range.first + (this - range.first mod range.last - range.first + 1)
public infix fun Long.mod(base: LongRange): Long = this % base

public operator fun Long.rem(range: IntRange): Int = range.first + (this - range.first mod range.last - range.first + 1)
public infix fun Long.mod(base: IntRange): Int = this % base


public inline fun <reified T> Map<Int, T>.toArray(): Array<T?> {
	val min = keys.min()
	val max = keys.max()

	if (min < 0) throw IllegalArgumentException("map contains negative keys")
	return Array(max + 1) { get(it) }
}

public fun <T> Map<Int, T>.xList(): List<T?> {
	val min = keys.min()
	val max = keys.max()

	if (min < 0) throw IllegalArgumentException("map contains negative keys")
	return List(max + 1) { get(it) }
}

public inline fun <reified T> Map<Int, T>.xArray(size: Int): Array<T?> {
	val min = keys.min()
	val max = keys.max()

	if (min < 0) throw IllegalArgumentException("map contains negative keys")
	if (max >= size) throw IllegalArgumentException("map contains value larger then target size")
	return Array(size) { get(it) }
}

public fun <T> Map<Int, T>.xList(size: Int): List<T?> {
	val min = keys.min()
	val max = keys.max()

	if (min < 0) throw IllegalArgumentException("map contains negative keys")
	if (max >= size) throw IllegalArgumentException("map contains value larger then target size")
	return List(size) { get(it) }
}


public inline fun <reified T> Map<Int, T>.xArray(default: T): Array<T> {
	val min = keys.min()
	val max = keys.max()

	if (min < 0) throw IllegalArgumentException("map contains negative keys")
	return Array(max + 1) { getOrDefault(it, default) }
}

public fun <T> Map<Int, T>.xList(default: T): List<T> {
	val min = keys.min()
	val max = keys.max()

	if (min < 0) throw IllegalArgumentException("map contains negative keys")
	return List(max + 1) { getOrDefault(it, default) }
}

public inline fun <reified T> Map<Int, T>.xArray(size: Int, default: T): Array<T> {
	val min = keys.min()
	val max = keys.max()

	if (min < 0) throw IllegalArgumentException("map contains negative keys")
	if (max >= size) throw IllegalArgumentException("map contains value larger then target size")
	return Array(size) { getOrDefault(it, default) }
}

public fun <T> Map<Int, T>.xList(size: Int, default: T): List<T> {
	val min = keys.min()
	val max = keys.max()

	if (min < 0) throw IllegalArgumentException("map contains negative keys")
	if (max >= size) throw IllegalArgumentException("map contains value larger then target size")
	return List(size) { getOrDefault(it, default) }
}


public fun IntArray.toLongArray(): LongArray {
	return LongArray(size) { this[it].toLong() }
}

public fun Array<Int>.toLongArray(): LongArray {
	return LongArray(size) { this[it].toLong() }
}

public fun List<Int>.toLongArray(): LongArray {
	return LongArray(size) { this[it].toLong() }
}

public fun <T> List<T>.mut(): MList<T> = this.toMutableList()
public fun <T> List<List<T>>.mut2(): MList<MList<T>> = this.map { it.mut() }.mut()
public fun <T> List<List<List<T>>>.mut3(): MList<MList<MList<T>>> = this.map { it.mut2() }.mut()

/**
 * The state after [steps] applications of [f], skipping ahead as soon as a state repeats (states need equals/hashCode).
 * States before [skipSteps] are not remembered, for when the first few aren't part of the cycle yet.
 */
public inline fun <T> pureStateLoop(start: T, steps: Sint, skipSteps: Sint, f: (T) -> T): T {
	require(steps >= 0.s) { "negative steps $steps" }
	var id = 0.s
	var state = start
	val seen = mutableMapOf<T, Sint>()
	val reverse = mutableListOf<T>(start)
	if (skipSteps <= 0.s) seen[start] = 0.s
	while (id < steps) {
		state = f(state)
		id++
		if (id > skipSteps) {
			val prev = seen[state]
			if (prev != null) return reverse[(steps mod (prev until id)).i]
			seen[state] = id
		}
		reverse.add(state)
	}
	return state
}

public inline fun <T> pureStateLoop(start: T, steps: Sint, f: (T) -> T): T = pureStateLoop(start, steps, 0.s, f)
public inline fun <T> pureStateLoop(start: T, steps: Long, f: (T) -> T): T = pureStateLoop(start, steps.s, 0.s, f)
public inline fun <T> pureStateLoop(start: T, steps: Int, f: (T) -> T): T = pureStateLoop(start, steps.s, 0.s, f)
public inline fun <T> pureStateLoop(start: T, steps: Long, skipSteps: Int, f: (T) -> T): T = pureStateLoop(start, steps.s, skipSteps.s, f)
public inline fun <T> pureStateLoop(start: T, steps: Int, skipSteps: Int, f: (T) -> T): T = pureStateLoop(start, steps.s, skipSteps.s, f)

public inline fun <T> pureStateLoopScore(start: T, steps: Sint, f: (T) -> Pair<T, Sint>): Sint =
	pureStateLoopScore(start, steps, 0.s, f)
public inline fun <T> pureStateLoopScore(start: T, steps: Long, f: (T) -> Pair<T, Sint>): Sint =
	pureStateLoopScore(start, steps.s, 0.s, f)
public inline fun <T> pureStateLoopScore(start: T, steps: Int, f: (T) -> Pair<T, Sint>): Sint =
	pureStateLoopScore(start, steps.s, 0.s, f)

public inline fun <T> pureStateLoopScore(start: T, steps: Sint, skipSteps: Sint, f: (T) -> Pair<T, Sint>): Sint {
	var id = 0.s
	var state = start
	val seen = mutableMapOf<T, Sint>()
	val reverse = mutableListOf<T>(start)
	val scores = mutableListOf(0.s)
	while (id < steps) {
		val (s, score) = f(state)
		state = s

		id++

		if (id > skipSteps) {
			val prev = seen[state]
			if (prev != null) {
				val oo = steps mod (prev until id)
				val loops = (steps - oo) / (id - prev)
				val scoreDiff = score - scores[prev]

				return scores[oo] + scoreDiff * loops.s
//			val diff = id - seen[state]!!
//			val oo = (1_000_000_000 - seen[state]!!) % diff
//			return seen.entries.find{it.value == seen[state]!! + oo}!!.key
			}

			seen[state] = id
		}

		reverse.add(state)
		scores.add(score)
	}
	return scores.last()
}

public class UPair<T>(public val first: T, public val second: T) {
	override fun equals(other: Any?): Boolean {
		if (this === other) return true
		if (other !is UPair<*>) return false

		return (first == other.first && second == other.second) ||
			(first == other.second && second == other.first)
	}

	override fun hashCode(): Int {
		val ha = first.hashCode()
		val hb = second.hashCode()
		// just xoring means that all pairs of the same elements will have the same hash, which is bad
		val mix = ha.toLong() * hb.toLong() shl 16
		return (ha xor hb xor mix.toInt())
	}

	override fun toString(): String {
		return "{$first, $second}"
	}

	public operator fun component1(): T = first
	public operator fun component2(): T = second
}

public infix fun <T> T.toU(other: T): UPair<T> = UPair(this, other)


public operator fun Boolean.inc(): Boolean = true
public operator fun Boolean.dec(): Boolean = false


public class SortKey(public val key: Any?) : Comparable<SortKey> {
	private fun comp(a: Any?, b: Any?): Int {
		return when {
			a == b -> 0
			a is Comparable<*> && b is Comparable<*> -> (a as Comparable<Any>).compareTo(b)
			a is List<*> && b is List<*> -> {
				val min = min(a.size, b.size)
				for (i in 0..<min) {
					val c = comp(a[i], b[i])
					if (c != 0) return c
				}
				a.size.compareTo(b.size)
			}

			a is Pair<*, *> && b is Pair<*, *> -> {
				val c = comp(a.first, b.first)
				if (c != 0) return c
				comp(a.second, b.second)
			}

			a is Triple<*, *, *> && b is Triple<*, *, *> -> {
				val c = comp(a.first, b.first)
				if (c != 0) return c
				val d = comp(a.second, b.second)
				if (d != 0) return d
				comp(a.third, b.third)
			}

			a is HetN && b is HetN -> comp(a.toList(), b.toList())
			a == null || b == null -> error("Can't compare because either a or b is null: $a, $b")
			else -> error("Can't compare ${a::class.java} and ${b::class.java}")
		}
	}

	override fun compareTo(other: SortKey): Int {
		return comp(this.key, other.key)
	}
}

public fun sortKey(key: Any?): SortKey = SortKey(key)
public fun Any?.asSortKey(): SortKey = SortKey(this)

public fun no(): Nothing = error("no")
public fun <T> no(like: T): T = error("no")

@Suppress("UNUSED_PARAMETER")
public inline fun <reified T> Any?.asEx(_example: T): T = this as? T ?: error("Can't cast $this to ${T::class.java}")

@MarkedB
public fun <T> Iterable<T>.b(): List<T> = drop(1) // Behead
@MarkedB
public fun <T> T.g(): List<T> = listOf(this) // Group
@MarkedB
public fun <T> Iterable<T>.h(): T = first() // Head
@MarkedB
public fun <T> Iterable<T>.k(): List<T> = dropLast(1) // Knife
@MarkedB
public fun <T> Iterable<T>.t(): T = last() // Tail


public fun <T> Iterable<T>.dropLast(n: Int): List<T> {
	val l = toList()
	require(n >= 0) { "Requested element count $n is less than zero." }
	return l.take((l.size - n).coerceAtLeast(0))
}

public inline fun <T> Iterable<T>.dropLastWhile(predicate: (T) -> Boolean): List<T> {
	val l = toList()
	if (!l.isEmpty()) {
		val iterator = l.listIterator(l.size)
		while (iterator.hasPrevious()) {
			if (!predicate(iterator.previous())) {
				return l.take(iterator.nextIndex() + 1)
			}
		}
	}
	return emptyList()
}

public enum class Colors(val colorCode: String) {
	BLACK("\u001B[0;30m"),
	RED("\u001B[0;31m"),
	GREEN("\u001B[0;32m"),
	YELLOW("\u001B[0;33m"),
	BLUE("\u001B[0;34m"),
	PURPLE("\u001B[0;35m"),
	CYAN("\u001B[0;36m"),
	WHITE("\u001B[0;37m"),

	BRIGHT_BLACK("\u001B[0;90m"),
	BRIGHT_RED("\u001B[0;91m"),
	BRIGHT_GREEN("\u001B[0;92m"),
	BRIGHT_YELLOW("\u001B[0;93m"),
	BRIGHT_BLUE("\u001B[0;94m"),
	BRIGHT_PURPLE("\u001B[0;95m"),
	BRIGHT_CYAN("\u001B[0;96m"),
	BRIGHT_WHITE("\u001B[0;97m"),
	;

	public companion object {
		public val colors: Map<String, Colors> = entries.associateBy { it.name }
	}

}

public fun String.color(color: Colors): String {
	return "${color.colorCode}$this\u001B[0m"
}

public fun String.color(color: String): String = color(Colors.colors[color.uppercase()] ?: throw IllegalArgumentException("Unknown color: $color"))
public fun Char.color(color: Colors): String = ("" + this).color(color)
public fun Char.color(color: String): String = ("" + this).color(color)
