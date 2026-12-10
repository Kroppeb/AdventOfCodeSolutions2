import me.kroppeb.aoc.helpers.InputSettings
import me.kroppeb.aoc.helpers.ex
import me.kroppeb.aoc.helpers.sint.s
import kotlin.test.Test
import kotlin.test.assertEquals

class ExTest {
	@Test
	fun `ex picks the example value only when running an example`() {
		val before = InputSettings.exampleBlock
		try {
			InputSettings.exampleBlock = null
			assertEquals(71, 71 ex 7)
			assertEquals(1000.s, 1000.s ex 10.s)
			InputSettings.useExample(2)
			assertEquals(7, 71 ex 7)
			assertEquals("small", "big" ex "small")
		} finally {
			InputSettings.exampleBlock = before
		}
	}
}
