import me.kroppeb.aoc.helpers.collections.counter
import kotlin.test.Test
import kotlin.test.assertEquals

class CounterTest {
	@Test
	fun `size tracks distinct elements`() {
		val c = listOf(1, 2, 1).counter()
		assertEquals(2, c.size)
		assertEquals(setOf(1, 2), c.toSet())
	}
}
