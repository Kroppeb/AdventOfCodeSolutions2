import me.kroppeb.aoc.helpers.Clock
import me.kroppeb.aoc.helpers.grid.grid
import me.kroppeb.aoc.helpers.grid.immutable
import me.kroppeb.aoc.helpers.grid.mutableGrid
import me.kroppeb.aoc.helpers.point.toP
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GridTest {
	private val rows = listOf("ab", "cd")

	@Test
	fun `EN origin is bottom left`() {
		Clock(3, 12)
		val g = rows.grid()
		assertEquals('c', g[0 toP 0])
		assertEquals('d', g[1 toP 0])
		assertEquals('a', g[0 toP 1])

		val m = rows.map { it.toList() }.mutableGrid()
		m[1 toP 0] = 'X'
		assertEquals(listOf('c', 'X'), m.items[1])
	}

	@Test
	fun `WS origin is top right`() {
		Clock(9, 6)
		val g = rows.grid()
		assertEquals('b', g[0 toP 0])
		assertEquals('a', g[1 toP 0])
		assertEquals('d', g[0 toP 1])

		val m = rows.map { it.toList() }.mutableGrid()
		m[0 toP 1] = 'X'
		assertEquals(listOf('c', 'X'), m.items[1])
	}

	@Test
	fun `single row grid`() {
		Clock(3, 6)
		assertEquals('c', listOf("abc").grid()[2 toP 0])
	}

	@Test
	fun `mutable grid equals its copy`() {
		Clock(3, 6)
		val m = rows.map { it.toList() }.mutableGrid()
		assertEquals(m, rows.map { it.toList() }.mutableGrid())
	}

	@Test
	fun `mutable grid point keeps its hash when the grid is written`() {
		Clock(3, 6)
		val m = rows.map { it.toList() }.mutableGrid()
		val p = m.getBp(0 toP 0)
		val set = hashSetOf(p)
		p.v = 'z'
		assertTrue(p in set)
	}

	@Test
	fun `immutable snapshot is independent`() {
		Clock(3, 6)
		val m = rows.map { it.toList() }.mutableGrid()
		val snapshot = m.immutable()
		m[1 toP 1] = 'Q'
		assertEquals('d', snapshot[1 toP 1])
	}
}
