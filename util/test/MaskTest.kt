import me.kroppeb.aoc.helpers.emptyMask
import kotlin.test.Test
import kotlin.test.assertEquals

class MaskTest {
	@Test
	fun `iterating a large mask leaves it intact`() {
		val mask = (0 until 100).toList().emptyMask() + 3 + 70
		assertEquals(listOf(3, 70), mask.toList())
		assertEquals(listOf(3, 70), mask.toList())
	}

	@Test
	fun `inverting with a base size that is a multiple of 64`() {
		assertEquals(64, (0 until 64).toList().emptyMask().inv().size)
		assertEquals(128, (0 until 128).toList().emptyMask().inv().size)
	}
}
