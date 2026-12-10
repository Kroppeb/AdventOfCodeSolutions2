import me.kroppeb.aoc.helpers.collections.UnionFind
import me.kroppeb.aoc.helpers.collections.uf
import me.kroppeb.aoc.helpers.fixedPoint
import me.kroppeb.aoc.helpers.fixedPointBy
import me.kroppeb.aoc.helpers.graph.*
import me.kroppeb.aoc.helpers.grid.*
import me.kroppeb.aoc.helpers.e
import me.kroppeb.aoc.helpers.point.*
import me.kroppeb.aoc.helpers.repeatWhileChanged
import me.kroppeb.aoc.helpers.sint.s
import me.kroppeb.aoc.helpers.untilStable
import me.kroppeb.aoc.helpers.toU
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class FixedPointTest {
	@Test
	fun `fixedPoint stops when the value repeats`() {
		assertEquals(5, 40.fixedPoint { if (it % 2 == 0) it / 2 else it })
		assertEquals(5, 5.fixedPoint { it })
	}

	@Test
	fun `fixedPointBy compares keys`() {
		val r = listOf(5, 3, 8).fixedPointBy({ it.size }) { l -> l.filter { it > 4 } }
		assertEquals(listOf(5, 8), r)
	}

	@Test
	fun `untilStable counts changing rounds`() {
		val todo = mutableListOf(3, 2, 1)
		val done = mutableSetOf(0)
		val rounds = untilStable {
			for (t in todo.toList()) if (t - 1 in done) { done += t; todo -= t; changed() }
		}
		assertEquals(setOf(0, 1, 2, 3), done)
		assertEquals(3, rounds) // walking 3, 2, 1 resolves one item per round
	}

	@Test
	fun `repeatWhileChanged`() {
		var n = 10
		assertEquals(10, repeatWhileChanged { if (n > 0) { n--; true } else false })
	}
}

class DistancesTest {
	private fun line(it: Int) = listOf(it - 1, it + 1).filter { it in 0..10 }

	@Test
	fun `bfs distances and layers`() {
		val d = bfsDistances(3) { line(it) }
		assertEquals(7.s, d[10])
		assertEquals(3.s, d[0])
		assertEquals(listOf(3), d.keys.take(1))
		assertEquals(mapOf(3 to 0.s, 2 to 1.s, 4 to 1.s), bfsDistances(3, maxDist = 1.s) { line(it) })
		val layers = bfsLayers(3) { line(it) }
		assertEquals(listOf(setOf(3), setOf(2, 4), setOf(1, 5)), layers.take(3).toList())
		assertEquals(8, layers.count())
		assertEquals(setOf(0, 6), bfsLayer(3, 3) { line(it) })
		assertEquals(emptySet(), bfsLayer(3, 50) { line(it) })
		// infinite graph: only as much as asked for is computed
		assertEquals(setOf(-2, 2), bfsLayer(0, 2) { listOf(it - 1, it + 1) })
		assertEquals((0 toP 0).manRing(4).toSet(), (0 toP 0).bfsLayer(4) { it.getQuadNeighbours() })
		assertEquals(0.s, listOf(0, 10).bfsDistancesL { line(it) }[10])
		assertEquals(5.s, listOf(0, 10).bfsDistancesL { line(it) }[5])
	}

	@Test
	fun `dijkstra distances`() {
		// 0 -> 1 costs 5, 0 -> 2 -> 1 costs 1 + 1
		val edges = mapOf(0 to listOf(1 to 5.s, 2 to 1.s), 2 to listOf(1 to 1.s))
		val d = dijkstraDistances(0) { edges[it].orEmpty() }
		assertEquals(mapOf(0 to 0.s, 2 to 1.s, 1 to 2.s), d)
		assertEquals(mapOf(0 to 0.s, 2 to 1.s), dijkstraDistances(0, maxCost = 1.s) { edges[it].orEmpty() })
	}

	@Test
	fun `visit counts on all cheapest paths`() {
		// diamond 0 -> {1, 2} -> 3, plus a dead branch 0 -> 4 -> 5 (too long)
		val edges = mapOf(0 to listOf(1, 2, 4), 1 to listOf(3), 2 to listOf(3), 4 to listOf(5), 5 to listOf(3))
		val r = dijkstraAll(0, { it == 3 }) { edges[it].orEmpty().map { n -> n to 1.s } }
		assertEquals(2.s, r.totalCount)
		assertEquals(setOf(0, 1, 2, 3), r.onPaths)
		assertEquals(mapOf(0 to 2.s, 1 to 1.s, 2 to 1.s, 3 to 2.s), r.visitCounts)
		assertEquals(mapOf(0 to 2.s, 1 to 1.s, 2 to 1.s, 3 to 1.s), r.pathsFrom)
	}
}

class UnionFindTest {
	@Test
	fun `typed groups`() {
		val uf = UnionFind<String>()
		assertEquals(true, uf.join("a", "b"))
		assertEquals(false, uf.join("b", "a"))
		uf.join("c", "d")
		uf.join("d", "e")
		uf.reg("f")
		assertEquals(setOf(setOf("a", "b"), setOf("c", "d", "e"), setOf("f")), uf.groups().toSet())
		assertEquals(3, uf.sizeOf("e"))
		assertEquals(setOf("a", "b"), uf.groupOf("a"))
		assertEquals(3, uf.size)
		assertEquals(4, listOf(1, 2, 3, 4).uf().size)
	}
}

class RingsTest {
	private val o = 0 toP 0

	// brute force over a square that is big enough, to compare every shape against
	private fun brute(r: Int, keep: (Point) -> Boolean) = (-r..r).flatMap { x -> (-r..r).map { y -> x toP y } }.filter(keep).toSet()

	@Test
	fun `every shape matches brute force, without duplicates`() {
		for (d in 0..7) {
			fun check(expected: Set<Point>, actual: List<Point>) {
				assertEquals(expected, actual.toSet(), "d=$d")
				assertEquals(actual.size, actual.toSet().size, "duplicates at d=$d")
			}
			check(brute(d) { it.manDist() == d.s }, o.manRing(d))
			check(brute(d) { it.manDist() <= d.s }, o.manBall(d))
			check(brute(d) { it.chebyshevDist() == d.s }, o.chebyshevRing(d))
			check(brute(d) { it.chebyshevDist() <= d.s }, o.chebyshevBall(d))
			check(brute(d) { it.sqrDist() == d.s }, o.sqrRing(d))
			check(brute(d) { it.sqrDist() <= d.s }, o.sqrBall(d))
			check(brute(d) { it.sqrDist() <= (d * d).s }, o.euclidBall(d))
			check(brute(d + 1) { it.sqrDist().l in (d * d - d + 1L)..(d * d + d + 0L) || (d == 0 && it == o) }, o.euclidRing(d))
		}
		assertEquals(12, o.sqrRing(25).size)
		assertEquals(listOf(3 toP 4), (3 toP 4).manRing(0))
	}

	@Test
	fun `seq versions are lazy and rings come in order`() {
		assertFailsWith<IllegalArgumentException> { o.manRingSeq(-1) } // checked eagerly, not on first iteration
		// stops as soon as a match is found, even on a ring of 4 billion points
		assertEquals(-1_000_000_000 toP 0, o.manRingSeq(1_000_000_000).first())
		assertEquals(listOf(1, 4, 8, 12), o.manRings().take(4).map { it.size }.toList())
		assertEquals(listOf(1, 8, 16), o.chebyshevRings().take(3).map { it.size }.toList())
		// euclid rings partition the plane
		val rings = o.euclidRings().take(9).flatten().toList()
		assertEquals(rings.size, rings.toSet().size)
		assertEquals(o.sqrBall(8 * 8 + 8).toSet(), rings.toSet())
	}
}

class GridRingsTest {
	private val rows = listOf("abcde", "fghij", "klmno", "pqrst")
	private val g = rows.grid()

	@Test
	fun `grid shapes are the point shapes clipped to the grid`() {
		for (cell in g.bounds.map { g.getBp(it) }) for (d in 0..9) {
			fun check(expected: List<Point>, actual: List<BGP<Char>>) {
				assertEquals(expected.filter { it in g.bounds }.toSet(), actual.map { it.p }.toSet(), "${cell.p} d=$d")
				assertEquals(actual.size, actual.toSet().size)
			}
			check(cell.p.manRing(d), cell.manRing(d))
			check(cell.p.manBall(d), cell.manBall(d))
			check(cell.p.chebyshevRing(d), cell.chebyshevRing(d))
			check(cell.p.chebyshevBall(d), cell.chebyshevBall(d))
			check(cell.p.sqrRing(d), cell.sqrRing(d))
			check(cell.p.sqrBall(d), cell.sqrBall(d))
			check(cell.p.euclidRing(d), cell.euclidRing(d))
			check(cell.p.euclidBall(d), cell.euclidBall(d))
		}
	}

	@Test
	fun `ring sequences cover the grid once and then stop`() {
		for (cell in g.bounds.map { g.getBp(it) }) {
			for (rings in listOf(cell.manRings(), cell.chebyshevRings(), cell.euclidRings())) {
				val all = rings.toList()
				assert(all.last().isNotEmpty()) // ends at the farthest cell, not after it
				val cells = all.flatten()
				assertEquals(20, cells.size)
				assertEquals(20, cells.toSet().size)
			}
		}
		val corner = g.getBp(0 toP 0)
		assertEquals(listOf(1, 2, 3, 4, 4, 3, 2, 1), corner.manRings().map { it.size }.toList())
		// clipped, not filtered: a ring of 4 billion points around a corner costs nothing
		assertEquals(0, corner.manRingSeq(1_000_000_000).count())
		assertEquals(4, rows.e().mutableGrid().getBp(1 toP 1).manRing(1).size)
	}
}

class MutableUGraphTest {
	@Test
	fun `edges stay symmetric`() {
		val g = MutableUGraph<String>()
		assertEquals(true, g.connect("a", "b"))
		assertEquals(false, g.connect("b", "a"))
		g.connect("b", "c", 5.s)
		assertEquals(setOf("a", "c"), g.neighbours("b"))
		assertEquals(5.s, g.weight("c", "b"))
		assert(("c" toU "b") in g)
		assertEquals(2, g.edgeCount)
		assertEquals(true, g.disconnect("b", "a"))
		assertEquals(false, g.adjacent("a", "b"))
		assertEquals(0, g.degree("a"))
		assert("a" in g)
		assertEquals(listOf(setOf("a"), setOf("b", "c")), g.components())
		g.remove("b")
		assertEquals(0, g.degree("c"))
		assertEquals(setOf("a", "c"), g.nodes)
	}

	@Test
	fun `works with pathing and CGraph`() {
		val g = listOf(1 to 2, 2 to 3, 3 to 4, 1 to 5).toMutableUGraph()
		assertEquals(3, bfs(5, { it == 3 }) { g.neighbours(it) }!!.length)
		assertEquals(4.s, g.toCGraph().hopsFrom(4)[5])
		assertEquals(setOf(1, 2, 3, 4, 5), g.componentOf(1))
		val c = g.copy()
		c.disconnect(1, 2)
		assertEquals(1, g.components().size)
		assertEquals(2, c.components().size)
		assertEquals(setOf(1, 2), mapOf(1 to listOf(2), 3 to emptyList()).toMutableUGraph().componentOf(2))
	}
}
