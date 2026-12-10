import me.kroppeb.aoc.helpers.grid.*
import me.kroppeb.aoc.helpers.graph.*
import me.kroppeb.aoc.helpers.point.*
import me.kroppeb.aoc.helpers.sint.*
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

class AStarTest {
	init {
		me.kroppeb.aoc.helpers.Clock(6, 3)
	}

	// 2026 d10 part 2: broadcast moves to all robots; estimate = farthest robot's own distance to a shelter
	private fun broadcast(region: List<String>): Int {
		val g = region.grid()
		val robots = g.filter { it.v == '@' }
		val shelters = g.filter { it.v == 'S' }.toSet()
		val dist = bfsDistancesL(shelters) { it.getQuadNeighbours().filter { it.v != '#' } }
		val dirs = listOf(0 toP 1, 1 toP 0, 0 toP -1, -1 toP 0)
		return aStarUnit(robots, { rs -> rs.all { it in shelters } }, { rs -> rs.maxOf { dist[it]!! } }) { rs ->
			dirs.map { d -> rs.map { r -> r.offsetOrNull(d)?.takeIf { it.v != '#' } ?: r } }
		}!!.length
	}

	@Test
	fun `aStar on the 2026 d10 example`() {
		val region = """
			###################
			#@#...#@....#@....#
			#.#.#.#.###.#.#####
			#...#.#.#.#.#.#...#
			#.#####.#.#.#.#.#.#
			#....S#...#S#...#S#
			###################
		""".trimIndent().lines()
		assertEquals(21, broadcast(region))
	}

	@Test
	fun `aStar matches dijkstra and solves the real input`() {
		// with a zero estimate it is plain dijkstra
		val next = { n: Int -> listOf((n + 1) to 3.s, (n * 2) to 5.s) }
		assertEquals(dijkstra(1, { it == 37 }, next)!!.cost, aStar(1, { it == 37 }, { 0.s }, next)!!.cost)

		val input = File("../today/resources/10.txt").takeIf { it.exists() } ?: return
		val regions = input.readText().trim().split(Regex("\\n\\s*\\n")).map { it.lines() }
		val t = System.nanoTime()
		assertEquals(594958000L, regions.map { broadcast(it).toLong() }.reduce(Long::times))
		println("2026 d10 part 2 with aStarUnit: ${(System.nanoTime() - t) / 1_000_000} ms")
	}
}

class SearchProgressTest {
	private fun stderrOf(block: () -> Unit): String {
		val old = System.err
		val buf = java.io.ByteArrayOutputStream()
		System.setErr(java.io.PrintStream(buf, true))
		try { block() } finally { System.setErr(old) }
		return buf.toString()
	}

	@Test
	fun `slow searches print progress, fast ones stay quiet`() {
		val before = SearchSettings.progressAfterMs to SearchSettings.progressEveryMs
		try {
			// default 1 s: a quick search prints nothing
			assertEquals("", stderrOf { bfs(0, { it == 50_000 }) { listOf(it + 1) } })
			SearchSettings.progressAfterMs = 0
			SearchSettings.progressEveryMs = 0
			val out = stderrOf { bfs(0, { it == 50_000 }) { listOf(it + 1) } }
			assert(out.startsWith("[bfs ") && "dist " in out && "heap " in out) { out }
			assert("[dijkstra " in stderrOf { dijkstra(0, { it == 5_000 }) { listOf((it + 1) to 1.s) } })
			SearchSettings.progressAfterMs = null
			assertEquals("", stderrOf { bfs(0, { it == 50_000 }) { listOf(it + 1) } })
		} finally {
			SearchSettings.progressAfterMs = before.first
			SearchSettings.progressEveryMs = before.second
		}
	}
}
