import me.kroppeb.aoc.helpers.bsFirst
import me.kroppeb.aoc.helpers.bsFirstL
import me.kroppeb.aoc.helpers.bsLast
import me.kroppeb.aoc.helpers.bsLastI
import me.kroppeb.aoc.helpers.bsLastL
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import me.kroppeb.aoc.helpers.sint.s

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
	fun `bsLast with an upper bound where the predicate fails`() {
		// dd4962d returned upper - 1 or threw "predicate doesn't hold anywhere in range"
		assertEquals(10, bsLastI(0, 20) { it <= 10 })
		assertEquals(10L, bsLastL(0L, 20L) { it <= 10L })
		assertEquals(10.s, bsLast(0.s, 20.s) { it <= 10.s })
		assertEquals(-50, bsLastI(upper = 100) { it <= -50 })
		assertEquals(19, bsLastI(0, 20) { it <= 19 })
	}

	@Test
	fun `bsLast with a lower bound where the predicate fails`() {
		assertFails { bsLastI(5, 20) { it <= 3 } }
	}

	@Test
	fun `bsFirstL returns lower when it already holds`() {
		assertEquals(5L, bsFirstL(5L, 10L) { true })
	}
}
