import me.kroppeb.aoc.helpers.*
import me.kroppeb.aoc.helpers.sint.Sint
import me.kroppeb.aoc.helpers.sint.s
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MemoizeTest {
	@Test
	fun `self recursive memoize computes each argument once`() {
		var calls = 0
		val fib = memoize<Int, Sint> { n ->
			calls++
			if (n < 2) n.s else this(n - 1) + this(n - 2)
		}
		assertEquals(12586269025L.s, fib(50))
		assertEquals(51, calls)
		fib(50)
		assertEquals(51, calls)
	}

	@Test
	fun `two argument memoize`() {
		var calls = 0
		val paths = memoize { a: Int, b: Int ->
			calls++
			if (a == 0 || b == 0) 1.s else this(a - 1, b) + this(a, b - 1)
		}
		assertEquals(601080390.s, paths(16, 16))
		assertEquals(17 * 17 - 1, calls) // every (a, b) except (0, 0) is reached
	}

	@Test
	fun `three argument memoize distinguishes argument order`() {
		var calls = 0
		val f = memoize { a: Int, b: Int, c: String ->
			calls++
			"$a$b$c"
		}
		assertEquals("12x", f(1, 2, "x"))
		assertEquals("21x", f(2, 1, "x"))
		assertEquals("12x", f(1, 2, "x"))
		assertEquals(2, calls)
	}

	@Test
	fun `null results are cached`() {
		var calls = 0
		val f = memoize<Int, String?> { calls++; null }
		f(1)
		f(1)
		assertEquals(1, calls)
	}

	@Test
	fun `exceptions are cached and rethrown`() {
		var calls = 0
		val f = memoize<Int, Int> { calls++; error("boom $it") }
		assertFailsWith<IllegalStateException> { f(1) }
		assertFailsWith<IllegalStateException> { f(1) }
		assertEquals(1, calls)
	}
}

class YCombTest {
	@Test
	fun `yComb recurses through this`() {
		val r = yComb(10) { n: Int -> if (n == 0) 1.s else n.s * this(n - 1) }
		assertEquals(3628800.s, r)
	}

	@Test
	fun `receiver form`() {
		assertEquals(55.s, 10.yComb { n: Int -> if (n == 0) 0.s else n.s + this(n - 1) })
	}

	@Test
	fun `two argument yComb`() {
		val r = yComb(3, 3) { a: Int, b: Int -> if (a == 0 || b == 0) 1.s else this(a - 1, b) + this(a, b - 1) }
		assertEquals(20.s, r)
	}

	@Test
	fun `ret returns early from the current call`() {
		val r = yComb(5) { n: Int ->
			if (n == 0) ret(100.s)
			this(n - 1) + 1.s
		}
		assertEquals(105.s, r)
	}

	@Test
	fun `ret in a nested yComb only exits the inner one`() {
		val r = yComb(2) { n: Int ->
			val inner = yComb(n) { m: Int -> if (m >= 0) ret(m.s * 10.s) else 0.s }
			if (n == 0) inner else inner + this(n - 1)
		}
		assertEquals(30.s, r) // 20 + 10 + 0
	}

	@Test
	fun `without memoization every call runs`() {
		var calls = 0
		val r = yComb(15) { n: Int ->
			calls++
			if (n < 2) n.s else this(n - 1) + this(n - 2)
		}
		assertEquals(610.s, r)
		assertEquals(1973, calls)
	}

	@Test
	fun `useMemoization caches inside one yComb`() {
		YCombSettings.useMemoization(true)
		try {
			var calls = 0
			val r = yComb(60) { n: Int ->
				calls++
				if (n < 2) n.s else this(n - 1) + this(n - 2)
			}
			assertEquals(1548008755920L.s, r)
			assertEquals(61, calls)
		} finally {
			YCombSettings.useMemoization(false)
		}
	}

	@Test
	fun `useMemoization works with two arguments and ret`() {
		YCombSettings.useMemoization(true)
		try {
			var calls = 0
			val r = yComb(16, 16) { a: Int, b: Int ->
				calls++
				if (a == 0 || b == 0) ret(1.s)
				this(a - 1, b) + this(a, b - 1)
			}
			assertEquals(601080390.s, r)
			assertEquals(17 * 17 - 1, calls)
		} finally {
			YCombSettings.useMemoization(false)
		}
	}

	@Test
	fun `mapY and sumOfY run a yComb per element`() {
		val fact: YCombX1<Int, Sint> = { n -> if (n <= 1) 1.s else n.s * this(n - 1) }
		assertEquals(listOf(6.s, 24.s), listOf(3, 4).mapY(fact))
		assertEquals(30.s, listOf(3, 4).sumOfY(fact))
	}

	@Test
	fun `sumOfC recurses over children`() {
		val children = mapOf(0 to listOf(1, 2), 1 to listOf(3), 2 to emptyList(), 3 to emptyList<Int>())
		val size = yComb(0) { n: Int -> 1.s + children[n]!!.sumOfC() }
		assertEquals(4.s, size)
	}
}

class StateLoopTest {
	// 0, 3, 6, 9, 12, 8, 11, 7, 10, 6, ... : transient of 2, then a cycle of length 7
	private fun step(x: Int) = if (x >= 10) x - 4 else x + 3

	@Test
	fun `pureStateLoop matches brute force`() {
		for (n in 0..60) {
			assertEquals(0.applyNTimesOr0(n, ::step), pureStateLoop(0, n, ::step), "n=$n")
		}
	}

	@Test
	fun `pureStateLoop with a huge step count`() {
		val n = 1_000_000_000
		val expected = 0.applyNTimesOr0(2 + (n - 2) % 7, ::step)
		assertEquals(expected, pureStateLoop(0, n, ::step))
	}

	@Test
	fun `pureStateLoop when the start is on the cycle`() {
		for (n in 0..30) {
			assertEquals(n % 5, pureStateLoop(0, n) { (it + 1) % 5 }, "n=$n")
		}
	}

	@Test
	fun `pureStateLoop with a fixed point`() {
		assertEquals(0, pureStateLoop(17, 1_000_000) { it / 2 })
	}

	@Test
	fun `pureStateLoop with skipSteps`() {
		for (n in 0..40) {
			assertEquals(0.applyNTimesOr0(n, ::step), pureStateLoop(0, n, 5, ::step), "n=$n")
		}
	}

	private fun bruteScore(n: Int): Sint {
		var x = 0
		var total = 0.s
		repeat(n) {
			x = step(x)
			total += x.s
		}
		return total
	}

	private fun loopScore(n: Sint, skip: Sint = 0.s): Sint {
		var total = 0.s
		return pureStateLoopScore(0, n, skip) { s ->
			val nx = step(s)
			total += nx.s
			nx to total
		}
	}

	@Test
	fun `pureStateLoopScore matches brute force`() {
		for (n in 0..60) {
			assertEquals(bruteScore(n), loopScore(n.s), "n=$n")
		}
	}

	@Test
	fun `pureStateLoopScore with skipSteps`() {
		for (n in 0..40) {
			assertEquals(bruteScore(n), loopScore(n.s, 4.s), "n=$n")
		}
	}

	@Test
	fun `pureStateLoopScore with a huge step count`() {
		val n = 1_000_000_000_000L
		// cycle 6, 9, 12, 8, 11, 7, 10 sums to 63 per 7 steps, after the transient 3, 6
		val cycleStart = 2L
		val loops = (n - cycleStart) / 7
		val rest = ((n - cycleStart) % 7).toInt()
		val expected = bruteScore(cycleStart.toInt() + rest) + (loops * 63).s
		assertEquals(expected, loopScore(n.s))
	}
}

class GenerateAndApplyTest {
	@Test
	fun `generateTimes calls the generator n times`() {
		var c = 0
		assertEquals(listOf(0, 1, 2), generateTimes(3) { c++ })
		assertEquals(emptyList<Int>(), generateTimes(0) { c++ })
		assertEquals(listOf(3, 4), generateTimes(2.s) { c++ })
	}

	@Test
	fun `generateTimes with a seed excludes the seed`() {
		assertEquals(listOf(2, 4, 8), generateTimes(3, 1) { it * 2 })
		assertEquals(listOf(2, 4, 8), generateTimes(3.s, 1) { it * 2 })
		assertEquals(emptyList<Int>(), generateTimes(0, 1) { it * 2 })
	}

	@Test
	fun `generateStateTimes returns the outputs`() {
		val fibs = generateStateTimes(6, 0 to 1) { (a, b) -> (b to a + b) to a }
		assertEquals(listOf(0, 1, 1, 2, 3, 5), fibs)
	}

	@Test
	fun `applyNTimes`() {
		assertEquals(8, 1.applyNTimes(3) { it * 2 })
		assertEquals(8, 1.applyNTimes(3.s) { it * 2 })
		assertEquals(2, 1.applyNTimes(1) { it * 2 })
	}

	@Test
	fun `applyNTimes requires a positive count`() {
		assertFailsWith<IllegalArgumentException> { 1.applyNTimes<Int, Int>(0) { it * 2 } }
		assertEquals(1, 1.applyNTimesOr0(0) { it * 2 })
		assertEquals(1, 1.applyNTimesOr0(0.s) { it * 2 })
	}
}
