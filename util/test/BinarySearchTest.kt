import me.kroppeb.aoc.helpers.bsFirst
import me.kroppeb.aoc.helpers.bsFirstL
import me.kroppeb.aoc.helpers.bsLast
import me.kroppeb.aoc.helpers.bsLastI
import me.kroppeb.aoc.helpers.bsLastL
import kotlin.test.Test
import kotlin.test.assertEquals

class BinarySearchTest {
	@Test
	fun `list search can return the far end`() {
		assertEquals(3, listOf(1, 2, 3).bsLast { true })
		assertEquals(1, listOf(1, 2, 3).bsFirst { true })
	}

	@Test
	fun `int search near the top of the range`() {
		assertEquals(1_600_000_000, bsLastI { it <= 1_600_000_000 })
	}

	@Test
	fun `long search near the top of the range`() {
		assertEquals(5_000_000_000_000_000_000L, bsLastL { it <= 5_000_000_000_000_000_000L })
	}

	@Test
	fun `bsFirstL returns lower when it already holds`() {
		assertEquals(5L, bsFirstL(5L, 10L) { true })
	}
}
