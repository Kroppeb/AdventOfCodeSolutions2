import me.kroppeb.aoc.helpers.toU
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class UPairTest {
	@Test
	fun `equality ignores order`() {
		assertEquals(1 toU 2, 2 toU 1)
	}

	@Test
	fun `pairs with a shared element differ`() {
		assertNotEquals(1 toU 1, 1 toU 2)
		assertNotEquals(1 toU 2, 1 toU 1)
	}
}
