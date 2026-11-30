import me.kroppeb.aoc.helpers.point.toL
import me.kroppeb.aoc.helpers.point.toP
import kotlin.test.Test
import kotlin.test.assertEquals

class LineTest {
	@Test
	fun `iteration stops at the end`() {
		assertEquals(listOf(0 toP 0, 1 toP 0, 2 toP 0), ((0 toP 0) toL (2 toP 0)).toList())
	}
}
