import me.kroppeb.aoc.helpers.Clock
import me.kroppeb.aoc.helpers.graph.*
import me.kroppeb.aoc.helpers.grid.grid
import me.kroppeb.aoc.helpers.point.Point
import me.kroppeb.aoc.helpers.point.toP
import me.kroppeb.aoc.helpers.point.toB
import me.kroppeb.aoc.helpers.sint.s
import kotlin.test.*

class CGraphBuilderTest {
	@Test
	fun `con is bidirectional with weight 1`() {
		val gg = buildGraph<String> {
			"a" con "b"
			"b" con "c"
		}
		assertEquals(2, gg.bfs("a", "c")!!.length)
		assertEquals(2, gg.bfs("c", "a")!!.length)
		assertEquals(listOf("c", "b", "a"), gg.bfs("c", "a")!!.path)
		assertEquals(1.s, gg.neighbours["b"]!!["a"])
	}

	@Test
	fun `conAll with a list`() {
		val gg = buildGraph<String> { "hub" conAll listOf("x", "y", "z") }
		assertEquals(setOf("x", "y", "z"), gg["hub"].ns.map { it.value }.toSet())
		assertEquals(listOf("hub"), gg["x"].ns.map { it.value })
		assertEquals(2, gg.bfs("x", "z")!!.length)
	}

	@Test
	fun `conAll with weights`() {
		// NB: `"a" conAll mapOf("b" to 5, "c" to 2)` does not compile: the literal map is ambiguous between
		// the Map<T, Int> and Map<T, Long> overloads. Sint values or an explicitly typed map work.
		val gg = buildGraph<String> { "a" conAll mapOf("b" to 5.s, "c" to 2.s) }
		assertEquals(5.s, gg.dijkstra("a", "b")!!.cost)
		assertEquals(7.s, gg.dijkstra("b", "c")!!.cost)
		assertEquals(setOf(gg["b"] to 5.s, gg["c"] to 2.s), gg["a"].neighbours.toSet())
	}

	@Test
	fun `conAll with a typed Int map`() {
		val weights: Map<String, Int> = mapOf("b" to 5, "c" to 2)
		val gg = buildGraph<String> { "a" conAll weights }
		assertEquals(7.s, gg.dijkstra("b", "c")!!.cost)
	}

	@Test
	fun `weighted edges and dijkstra picks the cheap path`() {
		val gg = buildGraph<Char> {
			'a' to 'c' weight 5
			'a' con 'b'
			connect('b', 'c', 1.s)
		}
		assertEquals(2.s, gg.dijkstra('a', 'c')!!.cost)
		assertEquals(listOf('a', 'b', 'c'), gg.dijkstra('a', 'c')!!.path)
		assertEquals(1, gg.bfs('a', 'c')!!.length)
	}

	@Test
	fun `con0 is free`() {
		val gg = buildGraph<Int> {
			1 con0 2
			2 con 3
		}
		assertEquals(1.s, gg.dijkstra(1, 3)!!.cost)
	}

	@Test
	fun `a later edge between the same nodes overwrites the weight`() {
		val gg = buildGraph<Int> {
			1 to 2 weight 1
			1 to 2 weight 5
		}
		assertEquals(5.s, gg.dijkstra(1, 2)!!.cost)
	}

	@Test
	fun `multi start and end search`() {
		val gg = buildGraph<Int> { for (i in 0 until 10) i con i + 1 }
		assertEquals(2, gg.bfs(listOf(0, 7), listOf(5, 9))!!.length)
		assertEquals(2.s, gg.dijkstra(listOf(0, 7), 9)!!.cost)
	}

	@Test
	fun `unreachable and unknown nodes`() {
		val gg = buildGraph<Int> {
			1 con 2
			3 con 4
		}
		assertNull(gg.bfs(1, 4))
		assertNull(gg.dijkstra(1, 4))
		assertNull(gg.bfs(1, 99))
		assertEquals(emptyList(), gg[99].ns)
	}

	@Test
	fun `floodFill gives the component`() {
		val gg = buildGraph<Int> {
			1 con 2
			2 con 3
			4 con 5
		}
		assertEquals(setOf(1, 2, 3), gg.floodFill(1))
		assertEquals(setOf(4, 5), gg.floodFill(5))
		assertEquals(setOf(1, 2, 3, 4, 5), gg.floodFill(listOf(1, 4)))
	}

	@Test
	fun `values and nodes of a built graph`() {
		val gg = buildGraph<Int> { 1 conAll listOf(2, 3) }
		assertEquals(setOf(1, 2, 3), gg.values)
		assertEquals(setOf(1, 2, 3), gg.nodes.map { it.value }.toSet())
	}

	@Test
	fun `building twice fails`() {
		val b = GraphBuilder<Int>()
		b.connect(1, 2, 1.s)
		b.build()
		assertFailsWith<IllegalArgumentException> { b.build() }
		assertFailsWith<IllegalArgumentException> { b.connect(2, 3, 1.s) }
	}
}

class DirectedCGraphTest {
	@Test
	fun `toCGraph from a nested map is directed`() {
		val gg = mapOf("a" to mapOf("b" to 1.s), "b" to mapOf("c" to 2.s)).toCGraph()
		assertEquals(3.s, gg.dijkstra("a", "c")!!.cost)
		assertNull(gg.bfs("c", "a"))
		assertEquals(setOf("a", "b", "c"), gg.values)
		assertEquals(emptyMap(), gg.neighbours["c"])
	}

	@Test
	fun `toCGraph from pair keys is directed`() {
		val gg = mapOf((1 to 2) to 4.s, (1 to 3) to 1.s, (3 to 2) to 1.s).toCGraph()
		assertEquals(2.s, gg.dijkstra(1, 2)!!.cost)
		assertNull(gg.dijkstra(2, 1))
	}

	@Test
	fun `nodes include sink nodes`() {
		val gg = mapOf((1 to 2) to 1.s).toCGraph()
		assertEquals(setOf(1, 2), gg.nodes.map { it.value }.toSet())
	}

	@Test
	fun `roi keeps sink nodes of a directed graph`() {
		val gg = mapOf((1 to 2) to 1.s, (2 to 3) to 1.s).toCGraph()
		val small = gg.roi { it.value != 2 }
		assertEquals(setOf(1, 3), small.values)
		assertEquals(2.s, small.neighbours[1]!![3])
	}
}

class AllPairsAndRoiTest {
	@Test
	fun `allPairsShortestPath on a weighted chain`() {
		val gg = buildGraph<Char> {
			'a' to 'b' weight 2
			'b' to 'c' weight 3
			'a' to 'c' weight 10
		}
		val d = gg.allPairsShortestPath()
		assertEquals(5.s, d['a' to 'c'])
		assertEquals(5.s, d['c' to 'a'])
		assertEquals(0.s, d['b' to 'b'])
		assertEquals(9, d.size)
	}

	@Test
	fun `allPairsShortestPath leaves unreachable pairs out`() {
		val gg = buildGraph<Int> {
			1 con 2
			3 con 4
		}
		val d = gg.allPairsShortestPath()
		assertNull(d[1 to 3])
		assertEquals(1.s, d[3 to 4])
		assertEquals(8, d.size)
	}

	@Test
	fun `allPairsShortestPath agrees with dijkstra`() {
		val gg = buildGraph<Int> {
			for (i in 0 until 8) i to (i + 1) % 8 weight (i * 7) % 5 + 1
			0 to 4 weight 3
			2 to 6 weight 2
		}
		val d = gg.allPairsShortestPath()
		for (a in 0 until 8) for (b in 0 until 8) {
			assertEquals(gg.dijkstra(a, b)!!.cost, d[a to b], "$a -> $b")
		}
	}

	@Test
	fun `roi compresses a chain`() {
		val gg = buildGraph<Int> {
			1 con 2
			2 con 3
			3 to 4 weight 5
		}
		val small = gg.roi { it.value == 1 || it.value == 4 }
		assertEquals(setOf(1, 4), small.values)
		assertEquals(7.s, small.neighbours[1]!![4])
		assertEquals(7.s, small.neighbours[4]!![1])
		assertNull(small.neighbours[1]!![1])
	}

	@Test
	fun `roi keeps the shortest route`() {
		val gg = buildGraph<Char> {
			's' to 'x' weight 1
			'x' to 'e' weight 1
			's' to 'y' weight 1
			'y' to 'e' weight 5
		}
		val small = gg.roi { it.value in "se" }
		assertEquals(2.s, small.dijkstra('s', 'e')!!.cost)
	}
}

class GridGraphAndFloodFillTest {
	@BeforeTest
	fun clock() = Clock(6, 3)

	private val maze = listOf(
		"S.#",
		"..#",
		"#.E",
	)

	@Test
	fun `asQuadGraph with a wall predicate`() {
		val g = maze.grid()
		val gg = g.asQuadGraph { _, b -> b.v != '#' }
		val s = g.single { it.v == 'S' }
		val e = g.single { it.v == 'E' }
		assertEquals(4, gg.bfs(s, e)!!.length)
	}

	@Test
	fun `floodFill on a grid region includes the start`() {
		val g = listOf("..#", ".##", "#..").grid()
		val start = g.getBp(0 toP 0)
		val region = floodFill(start) { it.getQuadNeighbours().filter { n -> n.v == '.' } }
		assertEquals(setOf(0 toP 0, 0 toP 1, 1 toP 0), region.map { it.p }.toSet())
	}

	@Test
	fun `floodFill always includes the start`() {
		assertEquals(setOf(5), floodFill(5) { emptyList() })
		val g = listOf("#.").grid()
		val wall = g.getBp(0 toP 0)
		assertEquals(setOf(wall, g.getBp(0 toP 1)), floodFill(wall) { it.getQuadNeighbours().filter { n -> n.v == '.' } })
	}

	@Test
	fun `floodFill terminates on cycles`() {
		assertEquals((0 until 10).toSet(), floodFill(0) { listOf((it + 1) % 10, (it + 9) % 10) })
	}

	@Test
	fun `receiver and multi-source forms`() {
		assertEquals(setOf(3, 4, 5), 3.floodFill { if (it < 5) listOf(it + 1) else emptyList() })
		assertEquals(setOf(0, 1, 10, 11), floodFillL(listOf(0, 10)) { if (it % 10 == 0) listOf(it + 1) else emptyList() })
	}

	@Test
	fun `floodFillY with yields`() {
		val seen = floodFillY(1) { s -> if (s < 20) yieldFrom(listOf(s * 2, s * 3)) }
		assertEquals(setOf(1, 2, 3, 4, 6, 9, 8, 12, 18, 16, 24, 27, 36, 32, 48, 54), seen)
	}

	@Test
	fun `floodFill on points with a bounds check`() {
		val walls = setOf(1 toP 0, 1 toP 1, 0 toP 2)
		val b = (0 toP 0) toB (2 toP 2)
		val inside = floodFill(0 toP 0) { p: Point -> p.getQuadNeighbours().filter { it in b && it !in walls } }
		assertEquals(setOf(0 toP 0, 0 toP 1), inside)
	}
}
