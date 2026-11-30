import me.kroppeb.aoc.helpers.collections.LazySet
import me.kroppeb.aoc.helpers.collections.list.BiList
import me.kroppeb.aoc.helpers.collections.list.Het6
import me.kroppeb.aoc.helpers.collections.list.cyclic
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class CollectionsTest {
	@Test
	fun `BiList left side`() {
		val list = BiList<Int>()
		list.addRight(3)
		list.addLeft(2)
		list.addLeft(1)
		assertEquals(listOf(1, 2, 3), list.toList())
		assertEquals(2, list.get(-1))
	}

	@Test
	fun `CyclicList subList`() {
		val list = listOf(1, 2, 3).cyclic()
		assertEquals(emptyList(), list.subList(1, 1))
		assertEquals(listOf(1, 2, 3, 1, 2), list.subList(0, 5))
	}

	@Test
	fun `Het toList includes every element`() {
		assertEquals(listOf(1, 2, 3, 4, 5, 6), Het6(1, 2, 3, 4, 5, 6).toList())
	}

	@Test
	fun `LazySet iterates without duplicates`() {
		assertEquals(listOf(1, 2), LazySet.union(listOf(1, 2, 1), setOf(2)).toList())
	}

	@Test
	fun `LazySet difference containsAll`() {
		assertFalse(LazySet.difference(setOf(1, 2), setOf(2)).containsAll(listOf(1, 2)))
	}

	@Test
	fun `LazySet equals a regular set both ways`() {
		val lazy = LazySet.union(setOf(1), setOf(2))
		assertEquals(setOf(1, 2), lazy)
		assertEquals(lazy, setOf(1, 2))
		assertEquals(setOf(1, 2).hashCode(), lazy.hashCode())
	}
}
