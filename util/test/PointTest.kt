import me.kroppeb.aoc.helpers.Clock
import me.kroppeb.aoc.helpers.point.Bounds
import me.kroppeb.aoc.helpers.point.BoundsTree
import me.kroppeb.aoc.helpers.point.Point
import me.kroppeb.aoc.helpers.point.PointTransformers
import me.kroppeb.aoc.helpers.point.sortByClosestChebTo
import me.kroppeb.aoc.helpers.point.sortByClosestManTo
import me.kroppeb.aoc.helpers.point.sortByFurthestTo
import me.kroppeb.aoc.helpers.point.toP
import me.kroppeb.aoc.helpers.sint.s
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PointTest {
	@Test
	fun `diagonal reflector from one point to another`() {
		Clock(3, 6)
		val reflector = PointTransformers.ne(0 toP 0, 1 toP 1)
		assertEquals(1 toP 1, reflector.reflect(0 toP 0))
		assertFailsWith<IllegalArgumentException> { PointTransformers.ne(0 toP 0, 1 toP 0) }
	}

	@Test
	fun `sorting by distance metric`() {
		val origin = 0 toP 0
		assertEquals(listOf(0 toP 5, 3 toP 3), listOf(3 toP 3, 0 toP 5).sortByClosestManTo(origin))
		assertEquals(listOf(3 toP 3, 0 toP 5), listOf(0 toP 5, 3 toP 3).sortByClosestChebTo(origin))
		assertEquals(listOf(0 toP 5, 3 toP 3), listOf(3 toP 3, 0 toP 5).sortByFurthestTo(origin))
	}

	@Test
	fun `BoundsTree overwrite of a whole node`() {
		val tree = BoundsTree<Bounds, Point, Boolean>(Bounds(0 toP 0, 9 toP 0), false)
		tree[Bounds(0 toP 0, 4 toP 0)] = true
		tree[Bounds(0 toP 0, 9 toP 0)] = false
		assertEquals(0.s, tree.count { it })
	}

	@Test
	fun `merge with empty bounds`() {
		val b = Bounds(5 toP 5, 6 toP 6)
		assertEquals(b, Bounds.EMPTY.merge(b))
		assertEquals(b, b.merge(Bounds.EMPTY))
	}
}
