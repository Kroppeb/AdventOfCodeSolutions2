import me.kroppeb.aoc.helpers.crtE
import me.kroppeb.aoc.helpers.floorAverage
import me.kroppeb.aoc.helpers.hammingDistance
import me.kroppeb.aoc.helpers.modInv
import me.kroppeb.aoc.helpers.primeFactors
import me.kroppeb.aoc.helpers.sint.modInv
import me.kroppeb.aoc.helpers.sint.powMod
import me.kroppeb.aoc.helpers.sint.s
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MathTest {
	@Test
	fun `prime factors above the square root`() {
		assertEquals(listOf(103 to 1), 103.primeFactors())
		assertEquals(listOf(2 to 1, 101 to 1), 202.primeFactors())
	}

	@Test
	fun `crt with coprime moduli`() {
		assertEquals(23.s to 105.s, crtE(listOf(2.s to 3.s, 3.s to 5.s, 2.s to 7.s)))
	}

	@Test
	fun `crt with non-coprime moduli`() {
		assertEquals(7.s to 8.s, crtE(listOf(3.s to 4.s, 7.s to 8.s)))
		assertEquals(7.s to 12.s, crtE(listOf(1.s to 6.s, 3.s to 4.s)))
		assertEquals(1.s to 12.s, crtE(listOf(1.s to 6.s, 1.s to 4.s)))
	}

	@Test
	fun `crt without a solution`() {
		assertFailsWith<IllegalArgumentException> { crtE(listOf(2.s to 4.s, 3.s to 6.s)) }
	}

	@Test
	fun `hamming distance counts differences`() {
		assertEquals(1, hammingDistance(listOf(1, 2, 3), listOf(1, 2, 4)))
	}

	@Test
	fun `modular inverse of a negative number`() {
		assertEquals(2.s, (-3).s.modInv(7.s))
		assertEquals(6, (-1).modInv(7))
	}

	@Test
	fun `powMod with a base larger than the modulus`() {
		assertEquals(4.s, 5_000_000_000.s.powMod(2.s, 7.s))
	}

	@Test
	fun `floorAverage at the edges of the range`() {
		assertEquals(Int.MAX_VALUE - 1, floorAverage(Int.MAX_VALUE, Int.MAX_VALUE - 2))
		assertEquals(-1, floorAverage(Int.MIN_VALUE, Int.MAX_VALUE))
		assertEquals(-2, floorAverage(-3, 0))
	}
}
