import me.kroppeb.aoc.helpers.point.toL
import me.kroppeb.aoc.helpers.point.toP
import me.kroppeb.aoc.helpers.sint.s
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LineTest {
	@Test
	fun `iteration stops at the end`() {
		assertEquals(listOf(0 toP 0, 1 toP 0, 2 toP 0), ((0 toP 0) toL (2 toP 0)).toList())
	}
}

class LineEdgeCaseTest {
	@Test
	fun `stepped line contains its points`() {
		val line = (0 toP 0) toL (4 toP 4) step 2.s
		assertTrue(2 toP 2 in line)
		assertEquals(1, line.indexOf(2 toP 2))
	}

	@Test
	fun `index in a one point line`() {
		assertEquals(0, ((1 toP 1) toL (1 toP 1)).indexOf(1 toP 1))
	}

	@Test
	fun `empty subList`() {
		assertEquals(emptyList(), ((0 toP 0) toL (3 toP 0)).subList(1, 1))
	}
}
