import me.kroppeb.aoc.helpers.graph.bfs
import me.kroppeb.aoc.helpers.graph.bfsDist
import me.kroppeb.aoc.helpers.graph.dfs
import me.kroppeb.aoc.helpers.graph.dfsDist
import me.kroppeb.aoc.helpers.graph.dijkstra
import me.kroppeb.aoc.helpers.graph.dijkstraAll
import me.kroppeb.aoc.helpers.sint.s
import kotlin.test.Test
import kotlin.test.assertEquals

class PathingTest {
	@Test
	fun `bfs path runs from start to end`() {
		val result = bfs(0, { it == 2 }) { listOf(it + 1) }!!
		assertEquals(listOf(0, 1, 2), result.path)
		assertEquals(0, result.start)
	}

	@Test
	fun `dijkstra path runs from start to end`() {
		val result = dijkstra(0, { it == 2 }) { listOf(it + 1 to 1.s) }!!
		assertEquals(listOf(0, 1, 2), result.path)
		assertEquals(2.s, result.cost)
	}

	@Test
	fun `dfs terminates on a cycle`() {
		assertEquals(listOf(0, 1), dfs(0, { it == 1 }) { listOf(0, 1) }!!.path)
	}

	@Test
	fun `bfsDist path through a revisited state`() {
		val result = bfsDist(0, { s, d -> d == 2 && s == 0 }) { s, _ -> listOf(1 - s) }!!
		assertEquals(listOf(0, 1, 0), result.path)
	}

	@Test
	fun `dfsDist path through a revisited state`() {
		val result = dfsDist(0, { s, d -> d == 2 && s == 0 }) { s, _ -> listOf(1 - s) }!!
		assertEquals(listOf(0, 1, 0), result.path)
	}

	@Test
	fun `dijkstraAll with a zero-cost edge back to the start`() {
		val result = dijkstraAll(0, { it == 2 }) {
			when (it) {
				0 -> listOf(1 to 0.s, 2 to 1.s)
				1 -> listOf(0 to 0.s, 2 to 1.s)
				else -> emptyList()
			}
		}
		assertEquals(1.s, result.cost)
		assertEquals(2.s, result.totalCount)
	}
}
