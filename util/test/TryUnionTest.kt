import me.kroppeb.aoc.helpers.tryUnion
import me.kroppeb.aoc.helpers.sint.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TryUnionTest {
	private val max = Sint.MAX_VALUE
	private val min = Sint.MIN_VALUE

	@Test
	fun overlapsNeighboursAndGaps() {
		assertEquals(1.s..6.s, (1.s..3.s).tryUnion(4.s..6.s))
		assertEquals(1.s..6.s, (4.s..6.s).tryUnion(1.s..3.s))
		assertEquals(1.s..6.s, (1.s..5.s).tryUnion(3.s..6.s))
		assertEquals(1.s..6.s, (1.s..6.s).tryUnion(2.s..3.s))
		assertNull((1.s..3.s).tryUnion(5.s..6.s))
		assertNull((5.s..6.s).tryUnion(1.s..3.s))
	}

	@Test
	fun noOverflowAtTheEnds() {
		assertEquals(SintRange.INFINITE, SintRange.INFINITE.tryUnion(3.s..4.s))
		assertEquals(SintRange.INFINITE, (3.s..4.s).tryUnion(SintRange.INFINITE))
		assertEquals(0.s..max, (0.s..10.s).tryUnion(11.s..max))
		assertEquals(0.s..max, (11.s..max).tryUnion(0.s..10.s))
		assertEquals(min..0.s, (min..-11.s).tryUnion(-10.s..0.s))
		assertEquals(min..0.s, (-10.s..0.s).tryUnion(min..-11.s))
		assertNull((min..min).tryUnion(max..max))
		assertNull((max..max).tryUnion(min..min))
		assertNull((0.s..max).tryUnion(min..-2.s))
	}
}
