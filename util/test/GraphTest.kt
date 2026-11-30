import me.kroppeb.aoc.helpers.graph.GNode
import me.kroppeb.aoc.helpers.graph.allPairsShortestPath
import me.kroppeb.aoc.helpers.graph.buildGraph
import me.kroppeb.aoc.helpers.graph.roi
import me.kroppeb.aoc.helpers.graph.toCGraph
import me.kroppeb.aoc.helpers.sint.s
import kotlin.test.Test
import kotlin.test.assertEquals

class GraphTest {
	@Test
	fun `builder nodes are usable after build`() {
		lateinit var one: GNode<Int>
		buildGraph {
			one = node(1)
			1 con 2
		}
		assertEquals(listOf(2), one.ns.map { it.value })
	}
}

class AllPairsTest {
	@Test
	fun `self loop keeps distance 0`() {
		val dist = buildGraph<Int> { 1 to 1 weight 5; 1 con 2 }.allPairsShortestPath()
		assertEquals(0.s, dist[1 to 1])
	}

	@Test
	fun `distances to nodes without outgoing edges`() {
		val graph = mapOf((1 to 2) to 1.s, (2 to 3) to 1.s).toCGraph()
		assertEquals(2.s, graph.allPairsShortestPath()[1 to 3])
	}

	@Test
	fun `roi keeps isolated nodes`() {
		val graph = buildGraph<Int> { 1 con 2 }
		assertEquals(setOf(1), graph.roi { it.value == 1 }.values)
	}
}
