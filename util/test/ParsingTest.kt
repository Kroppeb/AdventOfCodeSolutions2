@file:Suppress("DEPRECATION")

import me.kroppeb.aoc.helpers.*
import me.kroppeb.aoc.helpers.collections.extensions.component6
import me.kroppeb.aoc.helpers.collections.extensions.component7
import me.kroppeb.aoc.helpers.collections.extensions.on
import me.kroppeb.aoc.helpers.point.toP
import me.kroppeb.aoc.helpers.sint.s
import me.kroppeb.aoc.helpers.sint.sum
import me.kroppeb.aoc.helpers.sint.toSint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ParsingNumbersTest {
	@Test
	fun `sints finds signed numbers`() {
		assertEquals(listOf(-3, 4, 10).s, "x=-3, y=4: 10".sints())
	}

	@Test
	fun `sints treats a dash between numbers as a minus sign`() {
		assertEquals(listOf(1, -5).s, "1-5".sints())
	}

	@Test
	fun `posSints ignores minus signs`() {
		assertEquals(listOf(1, 5).s, "1-5".posSints())
		assertEquals(listOf(3, 4).s, "x=-3, y=4".posSints())
	}

	@Test
	fun `sints of a string without numbers is empty`() {
		assertEquals(emptyList(), "".sints())
		assertEquals(emptyList(), "no digits here".sints())
	}

	@Test
	fun `sints handles longs`() {
		assertEquals(listOf(123456789012L).s, "id 123456789012".sints())
	}

	@Test
	fun `deprecated ints still parse`() {
		assertEquals(listOf(7, -2), "7 and -2".ints())
		assertEquals(listOf(7, 2), "7 and -2".posInts())
	}

	@Test
	fun `sint takes the first number and throws when there is none`() {
		assertEquals((-12).s, "abc -12 34".sint())
		assertEquals(12.s, "abc -12 34".posSint())
		assertNull("abc".getSint())
		assertFailsWith<NullPointerException> { "abc".sint() }
	}

	@Test
	fun `sints with a destructuring lambda`() {
		val (count, from, to) = "move 3 from 1 to 2".sints { (a, b, c) -> Triple(a, b, c) }
		assertEquals(3.s, count)
		assertEquals(1.s, from)
		assertEquals(2.s, to)
	}

	@Test
	fun `digits splits every single digit`() {
		assertEquals(listOf(1, 2, 3, 0).s, "a12b30".digits())
		assertEquals(listOf(1, 2, 3, 0), "a12b30".digitsI())
	}

	@Test
	fun `doubles parse decimals and signs`() {
		assertEquals(listOf(1.5, -2.0, 3.25), "1.5 -2 3.25".doubles())
	}

	@Test
	fun `lines of sints`() {
		assertEquals(listOf(listOf(1, 2).s, listOf(3).s, emptyList()), listOf("1 2", "3", "").sints())
		assertEquals(listOf(3.s, 3.s), listOf("1 2", "3").sints { it.sum() })
	}

	@Test
	fun `string to sint conversions`() {
		assertEquals(12.s, "12".s)
		assertEquals((-12).s, "-12".s)
		assertEquals(7.s, '7'.toSint())
	}
}

class ParsingWordsAndPointsTest {
	@Test
	fun `words are letter runs`() {
		assertEquals(listOf("Hello", "world", "foo", "bar"), "Hello, world 42 foo_bar".words())
		assertEquals("Hello", "  Hello world".word())
	}

	@Test
	fun `alphaNums include digits`() {
		assertEquals(listOf("a1", "b2", "c3"), "a1 b2-c3".alphaNums())
	}

	@Test
	fun `lines of words`() {
		assertEquals(listOf(listOf("a", "b"), listOf("c")), listOf("a b", "c 1").words())
	}

	@Test
	fun `points pairs up consecutive numbers`() {
		assertEquals(listOf(1 toP 2, 3 toP -4), "1,2 -> 3,-4".points())
	}

	@Test
	fun `points rejects a leftover number`() {
		val e = assertFailsWith<IllegalArgumentException> { "1,2,3".points() }
		assert("1,2,3" in e.message!!)
		assertFailsWith<IllegalArgumentException> { "1,2,3,4".points3D() }
	}

	@Test
	fun `point takes the first two numbers`() {
		assertEquals(-1 toP 5, "p=<-1,5> v=<2,3>".point())
		assertNull("p=<1>".getPoint())
	}

	@Test
	fun `points3D groups by three`() {
		assertEquals(listOf(1 toP 2 toP 3, 4 toP 5 toP 6), "1,2,3~4,5,6".points3D())
	}
}

class ParsingSplitTest {
	@Test
	fun `splitOnEmpty splits blocks`() {
		assertEquals(listOf(listOf("a", "b"), listOf("c")), listOf("a", "b", "", "c").splitOnEmpty())
	}

	@Test
	fun `splitOnEmpty with consecutive blank lines gives an empty block`() {
		assertEquals(listOf(listOf("a"), listOf(), listOf("b")), listOf("a", "", "", "b").splitOnEmpty())
	}

	@Test
	fun `splitOnEmpty keeps an empty block after a trailing blank line`() {
		// like String.split: a trailing separator yields an empty last block
		assertEquals(listOf(listOf("a"), listOf()), listOf("a", "").splitOnEmpty())
	}

	@Test
	fun `splitOnEmpty of no lines is one empty block`() {
		assertEquals(listOf(listOf()), emptyList<String>().splitOnEmpty())
	}

	@Test
	fun `split2 on a string splits at the first occurrence`() {
		assertEquals("abc" to "def", "abc: def".split2(": "))
		assertEquals("a" to "b:c", "a:b:c".split2(":"))
		assertEquals("" to "x", ":x".split2(":"))
	}

	@Test
	fun `split2 throws when the separator is missing`() {
		val e = assertFailsWith<IllegalArgumentException> { "abc".split2(":") }
		assertEquals("split2: \":\" not found in \"abc\"", e.message)
		assertFailsWith<IllegalArgumentException> { listOf(1, 2).split2(0) }
	}

	@Test
	fun `split2 on a list`() {
		assertEquals(listOf(1, 2) to listOf(3, 4), listOf(1, 2, 0, 3, 4).split2(0))
		assertEquals(listOf(1) to listOf(2, 0), listOf(1, 0, 2, 0).split2(0))
	}

	@Test
	fun `splitIn2 halves strings and lists`() {
		assertEquals("abc" to "def", "abcdef".splitIn2())
		assertEquals(listOf(1, 2) to listOf(3, 4), listOf(1, 2, 3, 4).splitIn2())
	}

	@Test
	fun `splitIn2 rejects odd lengths`() {
		assertFailsWith<IllegalArgumentException> { "abcde".splitIn2() }
	}

	@Test
	fun `splitIn splits into n equal parts`() {
		assertEquals(listOf("ab", "cd", "ef"), "abcdef".splitIn(3))
		assertEquals(listOf("ab", "cd", "ef"), "abcdef".splitIn(3.s))
		assertEquals(listOf(listOf(1), listOf(2), listOf(3)), listOf(1, 2, 3).splitIn(3))
	}

	@Test
	fun `splitAt takes and drops`() {
		assertEquals("ab" to "cdef", "abcdef".splitAt(2))
		assertEquals(listOf(1) to listOf(2, 3), listOf(1, 2, 3).splitAt(1))
	}
}

class ParsingDestructuringTest {
	@Test
	fun `e turns strings into char lists`() {
		assertEquals(listOf('a', 'b'), "ab".e())
		assertEquals(listOf(listOf('a', 'b'), listOf('c')), listOf("ab", "c").e())
	}

	@Test
	fun `strings destructure into chars`() {
		val (a, b, c) = "xyz"
		assertEquals(listOf('x', 'y', 'z'), listOf(a, b, c))
	}

	@Test
	fun `lists destructure past component5`() {
		val (_, _, _, _, _, f, g) = listOf(1, 2, 3, 4, 5, 6, 7)
		assertEquals(6, f)
		assertEquals(7, g)
	}

	@Test
	fun `string slicing by range`() {
		assertEquals("cde", "abcdefg"[2..4])
		assertEquals("cde", "abcdefg"[2.s..4.s])
		assertEquals(listOf('a', 'c', 'e', 'g'), "abcdefg"[0..6 step 2])
	}

	@Test
	fun `on destructures a list of exactly n`() {
		assertEquals(3, listOf(1, 2).on { a, b -> a + b })
		assertFailsWith<IllegalArgumentException> { listOf(1, 2, 3).on { a, b -> a + b } }
	}
}
