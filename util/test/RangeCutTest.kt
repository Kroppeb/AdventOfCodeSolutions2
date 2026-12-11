import me.kroppeb.aoc.helpers.*
import me.kroppeb.aoc.helpers.sint.*
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RangeCutTest {
	private fun r(a: Int, b: Int) = a.s..b.s
	private fun SintRange.vals() = if (isEmpty()) emptyList() else toList()

	@Test
	fun `cuts match filtering, for every small range and cut point`() {
		for (a in -3..6) for (b in a - 1..6) for (y in -5..8) {
			val range = r(a, b)
			val all = range.vals()
			val ys = y.s
			assertEquals(all.filter { it < ys }, range.below(y).vals(), "$range below $y")
			assertEquals(all.filter { it <= ys }, range.atMost(y).vals(), "$range atMost $y")
			assertEquals(all.filter { it > ys }, range.above(y).vals(), "$range above $y")
			assertEquals(all.filter { it >= ys }, range.atLeast(y).vals(), "$range atLeast $y")
			val (lt, eq, gt) = range.splitAt(y)
			assertEquals(all.filter { it < ys }, lt.vals())
			assertEquals(all.filter { it == ys }, eq.vals())
			assertEquals(all.filter { it > ys }, gt.vals())
		}
	}

	@Test
	fun `cuts at the ends of Sint don't overflow`() {
		val max = Sint.MAX_VALUE
		val min = Sint.MIN_VALUE
		assertTrue(SintRange.INFINITE.below(min).isEmpty())
		assertTrue(SintRange.INFINITE.above(max).isEmpty())
		assertEquals(min..-1.s, SintRange.INFINITE.below(0))
		assertEquals(1.s..max, SintRange.INFINITE.above(0))
		assertEquals(SintRange.INFINITE, SintRange.INFINITE.atLeast(min))
		assertEquals(SintRange.INFINITE, SintRange.INFINITE.atMost(max))
		val (lt, eq, gt) = SintRange.INFINITE.splitAt(max)
		assertEquals(min..(max - 1.s), lt)
		assertEquals(max..max, eq)
		assertTrue(gt.isEmpty())
	}

	@Test
	fun `range sets merge neighbours in one pass`() {
		assertEquals(listOf(r(0, 9)), listOf(r(0, 5), r(6, 9)).unions())
		assertEquals(listOf(r(0, 9)), listOf(r(6, 9), r(0, 5)).unions())
		assertEquals(listOf(r(0, 9)), listOf(r(0, 2), r(6, 9), r(3, 5)).unions())
		assertEquals(listOf(r(0, 2), r(4, 9)), listOf(r(0, 2), r(6, 9), r(4, 5)).unions())
		assertEquals(listOf(SintRange.INFINITE), listOf(r(0, 5), Sint.MIN_VALUE..-1.s, 6.s..Sint.MAX_VALUE).unions())

		val random = Random(11)
		repeat(2000) {
			val ranges = List(random.nextInt(1, 8)) { val a = random.nextInt(-10, 20); r(a, a + random.nextInt(-1, 6)) }
			val brute = ranges.flatMap { it.vals() }.toSortedSet().toList()
			val merged = ranges.unions()
			assertEquals(brute, merged.flatMap { it.vals() }, "$ranges")
			assertEquals(merged, merged.unions(), "$ranges: a second pass changed something")
			for ((x, y) in merged.zipWithNext()) assertTrue(y.first > x.last + 1.s, "$ranges: $x and $y should have merged")
		}
	}
}
