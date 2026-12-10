package me.kroppeb.aoc.helpers.grid

import me.kroppeb.aoc.helpers.point.*
import me.kroppeb.aoc.helpers.sint.Sint
import me.kroppeb.aoc.helpers.sint.s

// The rings and balls from point/rings.kt, on grid cells: only cells inside the grid, and the loops are clipped to the
// grid, so a huge ring around a cell near the edge costs only the part that is inside.
// manRing(d) is a List, manRingSeq(d) lazy, and manRings() the rings at distance 0, 1, 2, … up to the farthest cell
// (so it ends by itself; some euclid rings in between can be empty).

// --- BGP ---

private fun <T> BGP<T>.clip() = Clip.around(p, g.bounds)

public fun <T> BGP<T>.manRingSeq(d: Sint): Sequence<BGP<T>> = manRingIn(p, checkDist(d), clip()).map { g.getBp(it) }
public fun <T> BGP<T>.manRingSeq(d: Int): Sequence<BGP<T>> = manRingSeq(d.s)
public fun <T> BGP<T>.manRing(d: Sint): List<BGP<T>> = manRingSeq(d).toList()
public fun <T> BGP<T>.manRing(d: Int): List<BGP<T>> = manRingSeq(d.s).toList()
public fun <T> BGP<T>.manBallSeq(d: Sint): Sequence<BGP<T>> = manBallIn(p, checkDist(d), clip()).map { g.getBp(it) }
public fun <T> BGP<T>.manBallSeq(d: Int): Sequence<BGP<T>> = manBallSeq(d.s)
public fun <T> BGP<T>.manBall(d: Sint): List<BGP<T>> = manBallSeq(d).toList()
public fun <T> BGP<T>.manBall(d: Int): List<BGP<T>> = manBallSeq(d.s).toList()
public fun <T> BGP<T>.chebyshevRingSeq(d: Sint): Sequence<BGP<T>> = chebyshevRingIn(p, checkDist(d), clip()).map { g.getBp(it) }
public fun <T> BGP<T>.chebyshevRingSeq(d: Int): Sequence<BGP<T>> = chebyshevRingSeq(d.s)
public fun <T> BGP<T>.chebyshevRing(d: Sint): List<BGP<T>> = chebyshevRingSeq(d).toList()
public fun <T> BGP<T>.chebyshevRing(d: Int): List<BGP<T>> = chebyshevRingSeq(d.s).toList()
public fun <T> BGP<T>.chebyshevBallSeq(d: Sint): Sequence<BGP<T>> = chebyshevBallIn(p, checkDist(d), clip()).map { g.getBp(it) }
public fun <T> BGP<T>.chebyshevBallSeq(d: Int): Sequence<BGP<T>> = chebyshevBallSeq(d.s)
public fun <T> BGP<T>.chebyshevBall(d: Sint): List<BGP<T>> = chebyshevBallSeq(d).toList()
public fun <T> BGP<T>.chebyshevBall(d: Int): List<BGP<T>> = chebyshevBallSeq(d.s).toList()
public fun <T> BGP<T>.sqrRingSeq(d2: Sint): Sequence<BGP<T>> = checkDist(d2).let { sqrShellIn(p, it - 1, it, clip()) }.map { g.getBp(it) }
public fun <T> BGP<T>.sqrRingSeq(d2: Int): Sequence<BGP<T>> = sqrRingSeq(d2.s)
public fun <T> BGP<T>.sqrRing(d2: Sint): List<BGP<T>> = sqrRingSeq(d2).toList()
public fun <T> BGP<T>.sqrRing(d2: Int): List<BGP<T>> = sqrRingSeq(d2.s).toList()
public fun <T> BGP<T>.sqrBallSeq(d2: Sint): Sequence<BGP<T>> = sqrShellIn(p, -1, checkDist(d2), clip()).map { g.getBp(it) }
public fun <T> BGP<T>.sqrBallSeq(d2: Int): Sequence<BGP<T>> = sqrBallSeq(d2.s)
public fun <T> BGP<T>.sqrBall(d2: Sint): List<BGP<T>> = sqrBallSeq(d2).toList()
public fun <T> BGP<T>.sqrBall(d2: Int): List<BGP<T>> = sqrBallSeq(d2.s).toList()
public fun <T> BGP<T>.euclidRingSeq(r: Sint): Sequence<BGP<T>> = euclidRingIn(p, checkDist(r), clip()).map { g.getBp(it) }
public fun <T> BGP<T>.euclidRingSeq(r: Int): Sequence<BGP<T>> = euclidRingSeq(r.s)
public fun <T> BGP<T>.euclidRing(r: Sint): List<BGP<T>> = euclidRingSeq(r).toList()
public fun <T> BGP<T>.euclidRing(r: Int): List<BGP<T>> = euclidRingSeq(r.s).toList()
public fun <T> BGP<T>.euclidBallSeq(r: Sint): Sequence<BGP<T>> = checkDist(r).let { sqrShellIn(p, -1, it * it, clip()) }.map { g.getBp(it) }
public fun <T> BGP<T>.euclidBallSeq(r: Int): Sequence<BGP<T>> = euclidBallSeq(r.s)
public fun <T> BGP<T>.euclidBall(r: Sint): List<BGP<T>> = euclidBallSeq(r).toList()
public fun <T> BGP<T>.euclidBall(r: Int): List<BGP<T>> = euclidBallSeq(r.s).toList()

public fun <T> BGP<T>.manRings(): Sequence<List<BGP<T>>> =
	(0L..clip().maxMan).asSequence().map { d -> manRingIn(p, d, clip()).map { g.getBp(it) }.toList() }
public fun <T> BGP<T>.chebyshevRings(): Sequence<List<BGP<T>>> =
	(0L..clip().maxCheb).asSequence().map { d -> chebyshevRingIn(p, d, clip()).map { g.getBp(it) }.toList() }
public fun <T> BGP<T>.euclidRings(): Sequence<List<BGP<T>>> = clip().maxSqr.let { far ->
	generateSequence(0L) { it + 1 }.takeWhile { it * it - it < far || it == 0L }
		.map { d -> euclidRingIn(p, d, clip()).map { g.getBp(it) }.toList() }
}

// --- MBGP ---

private fun <T> MBGP<T>.clip() = Clip.around(p, g.bounds)

public fun <T> MBGP<T>.manRingSeq(d: Sint): Sequence<MBGP<T>> = manRingIn(p, checkDist(d), clip()).map { g.getBp(it) }
public fun <T> MBGP<T>.manRingSeq(d: Int): Sequence<MBGP<T>> = manRingSeq(d.s)
public fun <T> MBGP<T>.manRing(d: Sint): List<MBGP<T>> = manRingSeq(d).toList()
public fun <T> MBGP<T>.manRing(d: Int): List<MBGP<T>> = manRingSeq(d.s).toList()
public fun <T> MBGP<T>.manBallSeq(d: Sint): Sequence<MBGP<T>> = manBallIn(p, checkDist(d), clip()).map { g.getBp(it) }
public fun <T> MBGP<T>.manBallSeq(d: Int): Sequence<MBGP<T>> = manBallSeq(d.s)
public fun <T> MBGP<T>.manBall(d: Sint): List<MBGP<T>> = manBallSeq(d).toList()
public fun <T> MBGP<T>.manBall(d: Int): List<MBGP<T>> = manBallSeq(d.s).toList()
public fun <T> MBGP<T>.chebyshevRingSeq(d: Sint): Sequence<MBGP<T>> = chebyshevRingIn(p, checkDist(d), clip()).map { g.getBp(it) }
public fun <T> MBGP<T>.chebyshevRingSeq(d: Int): Sequence<MBGP<T>> = chebyshevRingSeq(d.s)
public fun <T> MBGP<T>.chebyshevRing(d: Sint): List<MBGP<T>> = chebyshevRingSeq(d).toList()
public fun <T> MBGP<T>.chebyshevRing(d: Int): List<MBGP<T>> = chebyshevRingSeq(d.s).toList()
public fun <T> MBGP<T>.chebyshevBallSeq(d: Sint): Sequence<MBGP<T>> = chebyshevBallIn(p, checkDist(d), clip()).map { g.getBp(it) }
public fun <T> MBGP<T>.chebyshevBallSeq(d: Int): Sequence<MBGP<T>> = chebyshevBallSeq(d.s)
public fun <T> MBGP<T>.chebyshevBall(d: Sint): List<MBGP<T>> = chebyshevBallSeq(d).toList()
public fun <T> MBGP<T>.chebyshevBall(d: Int): List<MBGP<T>> = chebyshevBallSeq(d.s).toList()
public fun <T> MBGP<T>.sqrRingSeq(d2: Sint): Sequence<MBGP<T>> = checkDist(d2).let { sqrShellIn(p, it - 1, it, clip()) }.map { g.getBp(it) }
public fun <T> MBGP<T>.sqrRingSeq(d2: Int): Sequence<MBGP<T>> = sqrRingSeq(d2.s)
public fun <T> MBGP<T>.sqrRing(d2: Sint): List<MBGP<T>> = sqrRingSeq(d2).toList()
public fun <T> MBGP<T>.sqrRing(d2: Int): List<MBGP<T>> = sqrRingSeq(d2.s).toList()
public fun <T> MBGP<T>.sqrBallSeq(d2: Sint): Sequence<MBGP<T>> = sqrShellIn(p, -1, checkDist(d2), clip()).map { g.getBp(it) }
public fun <T> MBGP<T>.sqrBallSeq(d2: Int): Sequence<MBGP<T>> = sqrBallSeq(d2.s)
public fun <T> MBGP<T>.sqrBall(d2: Sint): List<MBGP<T>> = sqrBallSeq(d2).toList()
public fun <T> MBGP<T>.sqrBall(d2: Int): List<MBGP<T>> = sqrBallSeq(d2.s).toList()
public fun <T> MBGP<T>.euclidRingSeq(r: Sint): Sequence<MBGP<T>> = euclidRingIn(p, checkDist(r), clip()).map { g.getBp(it) }
public fun <T> MBGP<T>.euclidRingSeq(r: Int): Sequence<MBGP<T>> = euclidRingSeq(r.s)
public fun <T> MBGP<T>.euclidRing(r: Sint): List<MBGP<T>> = euclidRingSeq(r).toList()
public fun <T> MBGP<T>.euclidRing(r: Int): List<MBGP<T>> = euclidRingSeq(r.s).toList()
public fun <T> MBGP<T>.euclidBallSeq(r: Sint): Sequence<MBGP<T>> = checkDist(r).let { sqrShellIn(p, -1, it * it, clip()) }.map { g.getBp(it) }
public fun <T> MBGP<T>.euclidBallSeq(r: Int): Sequence<MBGP<T>> = euclidBallSeq(r.s)
public fun <T> MBGP<T>.euclidBall(r: Sint): List<MBGP<T>> = euclidBallSeq(r).toList()
public fun <T> MBGP<T>.euclidBall(r: Int): List<MBGP<T>> = euclidBallSeq(r.s).toList()

public fun <T> MBGP<T>.manRings(): Sequence<List<MBGP<T>>> =
	(0L..clip().maxMan).asSequence().map { d -> manRingIn(p, d, clip()).map { g.getBp(it) }.toList() }
public fun <T> MBGP<T>.chebyshevRings(): Sequence<List<MBGP<T>>> =
	(0L..clip().maxCheb).asSequence().map { d -> chebyshevRingIn(p, d, clip()).map { g.getBp(it) }.toList() }
public fun <T> MBGP<T>.euclidRings(): Sequence<List<MBGP<T>>> = clip().maxSqr.let { far ->
	generateSequence(0L) { it + 1 }.takeWhile { it * it - it < far || it == 0L }
		.map { d -> euclidRingIn(p, d, clip()).map { g.getBp(it) }.toList() }
}
