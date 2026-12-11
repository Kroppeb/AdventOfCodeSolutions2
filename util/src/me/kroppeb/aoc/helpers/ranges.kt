package me.kroppeb.aoc.helpers

import me.kroppeb.aoc.helpers.sint.*
import kotlin.collections.drop

public fun SintRange.intersect(other: SintRange): SintRange {
	val start = maxOf(this.first, other.first)
	val endInclusive = minOf(this.last, other.last)
	return start..endInclusive
}

public fun IntRange.intersect(other: SintRange): SintRange = this.s.intersect(other)

public fun SintRange.intersect(other: IntRange): SintRange = this.intersect(other.s)


public fun SintRange.merge(other: SintRange): SintRange {
	val start = minOf(this.first, other.first)
	val endInclusive = maxOf(this.last, other.last)
	return start..endInclusive
}

public fun IntRange.merge(other: SintRange): SintRange = this.s.merge(other)

public fun SintRange.merge(other: IntRange): SintRange = this.merge(other.s)

/** Merges overlapping or neighbouring ranges (`1..3` and `4..6` give `1..6`); null if there's a gap between them. */
public fun SintRange.tryUnion(other: SintRange): SintRange? {
	// `other.last < first` means first > MIN, so `first - 1` can't overflow; same for `last + 1` on the other side
	if (other.last < first && other.last != first - 1.s) return null
	if (other.first > last && other.first != last + 1.s) return null
	return merge(other)
}

public fun IntRange.tryUnion(other: SintRange): SintRange? = this.s.tryUnion(other)

public fun SintRange.tryUnion(other: IntRange): SintRange? = this.tryUnion(other.s)

public fun Iterable<SintRange>.intersect(): SintRange = reduce { a, b -> a.intersect(b) }
public fun Iterable<SintRange>.merge(): SintRange = reduce { a, b -> a.merge(b) }
public fun Iterable<SintRange>.union(): SintRangeSet = SintRangeSet(this)
public fun Iterable<SintRange>.unions(): List<SintRange> = union().ranges.values.toList()
public fun Iterable<SintRange>.unionsOld(): List<SintRange> {
	val x = sortedBy { it.first }
	val y = mutableListOf(x.first())
	for (i in x.drop(1)) {
		val last = y.last()

		when(val union = last.tryUnion(i)) {
			null -> y.add(i)
			else -> y[y.lastIndex] = union
		}
	}
	return y
}

/**
 * Splits **[other]** (the argument!) at the edges of this range: `cut.fracture(r)` gives the pieces of `r`.
 * `(3..5).fracture(0..9)` is `[0..2, 3..5, 6..9]`, but `(0..9).fracture(3..5)` is just `[3..5]`.
 * To cut a range at a value, [splitAt], [below], [above], [atMost] and [atLeast] are harder to get backwards.
 */
public fun SintRange.fracture(other: SintRange): List<SintRange> = fractureOrNull(other).filterNotNull()
public fun SintRange.fractureOrEmpty(other: SintRange): List<SintRange> = fractureOrNull(other).map { it ?: SintRange.EMPTY }


/**
 * Returns a tripple (Pre, Intersection, Post)
 */
public fun SintRange.fractureOrNull(other: SintRange): List<SintRange?> {
	if (other.last < first) return listOf(other, null, null)
	if (other.first > last) return listOf(null, null, other)

	val intersect = intersect(other)

	val x = if (other.first < first) {
		if (other.last > last) {
			listOf(
				other.first until intersect.first,
				intersect,
				intersect.endExclusive..other.last,
			)
		} else {
			listOf(
				other.first until intersect.first,
				intersect,
				null,
			)
		}
	} else {
		if (other.last > last) {
			listOf(
				null,
				intersect,
				intersect.endExclusive..other.last,
			)
		} else {  // the regions are equal
			listOf(
				null,
				intersect,
				null,
			)
		}
	}

	require(x.filterNotNull().pairWise().all { (a, b) -> a.intersect(b).isEmpty() })

	return x
}

public fun SintRange.exactCenter(): Sint {
	require(!isEmpty()) { "Range is empty" }
	require(first divBy 2 == last divBy 2) { "Range is not centered" }

	// avoid overflow
	return if (first <= 0 && last >= 0) {
		(first + last) / 2
	} else {
		first + (last - first) / 2
	}
}

// Cutting a range at a value. Each returns a part of this range, possibly empty (check with isEmpty()).
// For `x < y` style conditions: the values where it holds are `r.below(y)`, the rest `r.atLeast(y)`.

/** The values of this range that are `< y`. */
public fun SintRange.below(y: Sint): SintRange =
	if (y <= first) SintRange.EMPTY else first..minOf(last, y - 1.s) // y > first >= MIN, so y - 1 can't overflow

/** The values of this range that are `<= y`. */
public fun SintRange.atMost(y: Sint): SintRange =
	if (y < first) SintRange.EMPTY else first..minOf(last, y)

/** The values of this range that are `> y`. */
public fun SintRange.above(y: Sint): SintRange =
	if (y >= last) SintRange.EMPTY else maxOf(first, y + 1.s)..last // y < last <= MAX, so y + 1 can't overflow

/** The values of this range that are `>= y`. */
public fun SintRange.atLeast(y: Sint): SintRange =
	if (y > last) SintRange.EMPTY else maxOf(first, y)..last

/** Splits this range around [y] into (`< y`, `== y`, `> y`), any of them possibly empty: `val (lt, eq, gt) = r.splitAt(y)`. */
public fun SintRange.splitAt(y: Sint): Triple<SintRange, SintRange, SintRange> =
	Triple(below(y), if (y in this) y..y else SintRange.EMPTY, above(y))

public fun SintRange.below(y: Int): SintRange = below(y.s)
public fun SintRange.atMost(y: Int): SintRange = atMost(y.s)
public fun SintRange.above(y: Int): SintRange = above(y.s)
public fun SintRange.atLeast(y: Int): SintRange = atLeast(y.s)
public fun SintRange.splitAt(y: Int): Triple<SintRange, SintRange, SintRange> = splitAt(y.s)
