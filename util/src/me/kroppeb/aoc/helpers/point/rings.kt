package me.kroppeb.aoc.helpers.point

import me.kroppeb.aoc.helpers.sint.Sint
import me.kroppeb.aoc.helpers.sint.s

// Rings are the points at exactly a distance, balls the points within it. Distance 0 gives just the point itself.
// Naming follows the rest of util:
//   manRing(d)     List<Point>
//   manRingSeq(d)  lazy Sequence<Point>: `p.manRingSeq(r + 1).first { … }` stops early and never stores the ring
//   manRings()     lazy Sequence<List<Point>> of the rings at distance 0, 1, 2, … (endless here; on a BGP it stops at the grid edge)
// Grid versions (BGP/MBGP, only cells inside the grid, without walking the outside part) are in grid/rings.kt.

/** Offsets allowed around the centre, inclusive. [NONE] allows everything. */
internal class Clip(val x0: Long, val x1: Long, val y0: Long, val y1: Long) {
	fun hasX(dx: Long) = dx in x0..x1
	fun hasY(dy: Long) = dy in y0..y1
	fun xFrom(lo: Long) = maxOf(lo, x0)
	fun xTo(hi: Long) = minOf(hi, x1)
	fun yFrom(lo: Long) = maxOf(lo, y0)
	fun yTo(hi: Long) = minOf(hi, y1)

	/** Largest Manhattan / Chebyshev / squared distance to any allowed offset (the far corner). */
	val maxMan get() = maxOf(-x0, x1) + maxOf(-y0, y1)
	val maxCheb get() = maxOf(maxOf(-x0, x1), maxOf(-y0, y1))
	val maxSqr get() = maxOf(-x0, x1).let { it * it } + maxOf(-y0, y1).let { it * it }

	companion object {
		val NONE = Clip(Long.MIN_VALUE / 4, Long.MAX_VALUE / 4, Long.MIN_VALUE / 4, Long.MAX_VALUE / 4)
		fun around(p: Point, b: Bounds) = Clip(b.xs.first.l - p.x.l, b.xs.last.l - p.x.l, b.ys.first.l - p.y.l, b.ys.last.l - p.y.l)
	}
}

private fun Point.offset(dx: Long, dy: Long): Point = (x.l + dx).s toP (y.l + dy).s

/** Floor of the square root; -1 for a negative [n]. */
internal fun isqrt(n: Long): Long {
	if (n < 0) return -1
	var r = Math.sqrt(n.toDouble()).toLong()
	while (r * r > n) r--
	while ((r + 1) * (r + 1) <= n) r++
	return r
}

internal fun checkDist(d: Sint): Long = d.l.also { require(it >= 0) { "negative distance $d" } }

// --- generators; every ring and ball goes column by column (dx ascending), only through allowed offsets ---

internal fun manRingIn(p: Point, n: Long, c: Clip): Sequence<Point> = sequence {
	for (dx in c.xFrom(-n)..c.xTo(n)) {
		val rest = n - Math.abs(dx)
		if (c.hasY(-rest)) yield(p.offset(dx, -rest))
		if (rest != 0L && c.hasY(rest)) yield(p.offset(dx, rest))
	}
}

internal fun manBallIn(p: Point, n: Long, c: Clip): Sequence<Point> = sequence {
	for (dx in c.xFrom(-n)..c.xTo(n)) {
		val rest = n - Math.abs(dx)
		for (dy in c.yFrom(-rest)..c.yTo(rest)) yield(p.offset(dx, dy))
	}
}

internal fun chebyshevRingIn(p: Point, n: Long, c: Clip): Sequence<Point> = sequence {
	if (n == 0L) {
		if (c.hasX(0) && c.hasY(0)) yield(p)
		return@sequence
	}
	for (dx in c.xFrom(-n)..c.xTo(n)) {
		if (dx == -n || dx == n) {
			for (dy in c.yFrom(-n)..c.yTo(n)) yield(p.offset(dx, dy))
		} else {
			if (c.hasY(-n)) yield(p.offset(dx, -n))
			if (c.hasY(n)) yield(p.offset(dx, n))
		}
	}
}

internal fun chebyshevBallIn(p: Point, n: Long, c: Clip): Sequence<Point> = sequence {
	for (dx in c.xFrom(-n)..c.xTo(n)) for (dy in c.yFrom(-n)..c.yTo(n)) yield(p.offset(dx, dy))
}

/** Points with lo < dx² + dy² <= hi (lo = -1 for a filled disc). */
internal fun sqrShellIn(p: Point, lo: Long, hi: Long, c: Clip): Sequence<Point> = sequence {
	val r = isqrt(hi)
	for (dx in c.xFrom(-r)..c.xTo(r)) {
		val dx2 = dx * dx
		val outer = isqrt(hi - dx2)
		val inner = isqrt(lo - dx2) // |dy| <= inner is too close; -1 when nothing in this column is
		if (inner < 0) {
			for (dy in c.yFrom(-outer)..c.yTo(outer)) yield(p.offset(dx, dy))
		} else {
			for (dy in c.yFrom(-outer)..c.yTo(-inner - 1)) yield(p.offset(dx, dy))
			for (dy in c.yFrom(inner + 1)..c.yTo(outer)) yield(p.offset(dx, dy))
		}
	}
}

internal fun euclidRingIn(p: Point, n: Long, c: Clip): Sequence<Point> =
	if (n == 0L) sqrShellIn(p, -1, 0, c) else sqrShellIn(p, n * n - n, n * n + n, c)

// --- lazy versions ---

/** Points at Manhattan distance exactly [d] (a diamond outline of 4d points), lazily. */
public fun Point.manRingSeq(d: Sint): Sequence<Point> = manRingIn(this, checkDist(d), Clip.NONE)
/** Points at Manhattan distance at most [d] (a filled diamond), lazily. */
public fun Point.manBallSeq(d: Sint): Sequence<Point> = manBallIn(this, checkDist(d), Clip.NONE)
/** Points at Chebyshev (king-move) distance exactly [d] (a square outline of 8d points), lazily. */
public fun Point.chebyshevRingSeq(d: Sint): Sequence<Point> = chebyshevRingIn(this, checkDist(d), Clip.NONE)
/** Points at Chebyshev distance at most [d] (a filled square of side 2d+1), lazily. */
public fun Point.chebyshevBallSeq(d: Sint): Sequence<Point> = chebyshevBallIn(this, checkDist(d), Clip.NONE)
/** Points whose squared Euclidean distance is exactly [d2] (lattice points on a circle; often few or none), lazily. */
public fun Point.sqrRingSeq(d2: Sint): Sequence<Point> = checkDist(d2).let { sqrShellIn(this, it - 1, it, Clip.NONE) }
/** Points with squared Euclidean distance at most [d2] (a filled disc), lazily. */
public fun Point.sqrBallSeq(d2: Sint): Sequence<Point> = sqrShellIn(this, -1, checkDist(d2), Clip.NONE)
/** Points within Euclidean distance [r], lazily: `sqrBallSeq(r * r)`. */
public fun Point.euclidBallSeq(r: Sint): Sequence<Point> = checkDist(r).let { sqrShellIn(this, -1, it * it, Clip.NONE) }
/**
 * Points whose Euclidean distance rounds to [r] (r² - r < dist² <= r² + r), lazily: a circle outline.
 * The rings for r = 0, 1, 2, … cover the plane exactly once.
 */
public fun Point.euclidRingSeq(r: Sint): Sequence<Point> = euclidRingIn(this, checkDist(r), Clip.NONE)

// --- sequences of rings: element d is the ring at distance d. Endless here; use take / first / takeWhile ---

public fun Point.manRings(): Sequence<List<Point>> = generateSequence(0L) { it + 1 }.map { manRingIn(this, it, Clip.NONE).toList() }
public fun Point.chebyshevRings(): Sequence<List<Point>> = generateSequence(0L) { it + 1 }.map { chebyshevRingIn(this, it, Clip.NONE).toList() }
public fun Point.euclidRings(): Sequence<List<Point>> = generateSequence(0L) { it + 1 }.map { euclidRingIn(this, it, Clip.NONE).toList() }

// --- list versions ---

public fun Point.manRing(d: Sint): List<Point> = manRingSeq(d).toList()
public fun Point.manBall(d: Sint): List<Point> = manBallSeq(d).toList()
public fun Point.chebyshevRing(d: Sint): List<Point> = chebyshevRingSeq(d).toList()
public fun Point.chebyshevBall(d: Sint): List<Point> = chebyshevBallSeq(d).toList()
public fun Point.sqrRing(d2: Sint): List<Point> = sqrRingSeq(d2).toList()
public fun Point.sqrBall(d2: Sint): List<Point> = sqrBallSeq(d2).toList()
public fun Point.euclidBall(r: Sint): List<Point> = euclidBallSeq(r).toList()
public fun Point.euclidRing(r: Sint): List<Point> = euclidRingSeq(r).toList()

// --- Int overloads ---

public fun Point.manRingSeq(d: Int): Sequence<Point> = manRingSeq(d.s)
public fun Point.manBallSeq(d: Int): Sequence<Point> = manBallSeq(d.s)
public fun Point.chebyshevRingSeq(d: Int): Sequence<Point> = chebyshevRingSeq(d.s)
public fun Point.chebyshevBallSeq(d: Int): Sequence<Point> = chebyshevBallSeq(d.s)
public fun Point.sqrRingSeq(d2: Int): Sequence<Point> = sqrRingSeq(d2.s)
public fun Point.sqrBallSeq(d2: Int): Sequence<Point> = sqrBallSeq(d2.s)
public fun Point.euclidBallSeq(r: Int): Sequence<Point> = euclidBallSeq(r.s)
public fun Point.euclidRingSeq(r: Int): Sequence<Point> = euclidRingSeq(r.s)
public fun Point.manRing(d: Int): List<Point> = manRing(d.s)
public fun Point.manBall(d: Int): List<Point> = manBall(d.s)
public fun Point.chebyshevRing(d: Int): List<Point> = chebyshevRing(d.s)
public fun Point.chebyshevBall(d: Int): List<Point> = chebyshevBall(d.s)
public fun Point.sqrRing(d2: Int): List<Point> = sqrRing(d2.s)
public fun Point.sqrBall(d2: Int): List<Point> = sqrBall(d2.s)
public fun Point.euclidBall(r: Int): List<Point> = euclidBall(r.s)
public fun Point.euclidRing(r: Int): List<Point> = euclidRing(r.s)
