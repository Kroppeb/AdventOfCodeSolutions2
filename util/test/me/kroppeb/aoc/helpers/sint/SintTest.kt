@file:Suppress("WrapUnaryOperator")

package me.kroppeb.aoc.helpers.sint

import kotlin.test.*

class SintTest {
	
	@Test
	fun testConversionFromIntAndBack() {
		assertEquals(0, 0.s.i)
		assertEquals(1, 1.s.i)
		assertEquals(-1, (-1).s.i)
		assertEquals(42, 42.s.i)
		assertEquals(-123, (-123).s.i)
		assertEquals(Int.MAX_VALUE, Int.MAX_VALUE.s.i)
		assertEquals(Int.MIN_VALUE, Int.MIN_VALUE.s.i)
	}
	
	@Test
	fun testConversionFromLongAndBack() {
		assertEquals(0L, 0L.s.l)
		assertEquals(1L, 1L.s.l)
		assertEquals(-1L, (-1L).s.l)
		assertEquals(Long.MAX_VALUE, Long.MAX_VALUE.s.l)
		assertEquals(Long.MIN_VALUE, Long.MIN_VALUE.s.l)
	}
	
	@Test
	fun testConversionFromString() {
		assertEquals(42.s, "42".s)
		assertEquals((-123).s, "-123".s)
		assertEquals(0.s, "0".s)
	}
	
	@Test
	fun testConversionToIntOverflow() {
		assertFailsWith<ArithmeticException> {
			(Int.MAX_VALUE.toLong() + 1).s.i
		}
		assertFailsWith<ArithmeticException> {
			(Int.MIN_VALUE.toLong() - 1).s.i
		}
	}
	
	@Test
	fun testConversionToDouble() {
		assertEquals(0.0, 0.s.d)
		assertEquals(42.0, 42.s.d)
		assertEquals(-123.0, (-123).s.d)
	}
	
	@Test
	fun testCanBeExactInt() {
		assertTrue(0.s.canBeExactInt())
		assertTrue(Int.MAX_VALUE.s.canBeExactInt())
		assertTrue(Int.MIN_VALUE.s.canBeExactInt())
		assertFalse((Int.MAX_VALUE.toLong() + 1).s.canBeExactInt())
		assertFalse((Int.MIN_VALUE.toLong() - 1).s.canBeExactInt())
	}
	
	@Test
	fun testAddition() {
		assertEquals(5.s, (2.s + 3.s))
		assertEquals(0.s, ((-1).s + 1.s))
		assertEquals(-10.s, ((-5).s + (-5).s))
	}
	
	@Test
	fun testAdditionWithInt() {
		assertEquals(5.s, 2.s + 3)
		assertEquals(5.s, 2 + 3.s)
	}
	
	@Test
	fun testAdditionWithLong() {
		assertEquals(5.s, 2.s + 3L)
		assertEquals(5.s, 2L + 3.s)
	}
	
	@Test
	fun testAdditionOverflow() {
		assertFailsWith<ArithmeticException> {
			Sint.MAX_VALUE + 1.s
		}
		assertFailsWith<ArithmeticException> {
			Sint.MIN_VALUE + (-1).s
		}
	}
	
	@Test
	fun testSubtraction() {
		assertEquals(2.s, 5.s - 3.s)
		assertEquals(-2.s, 3.s - 5.s)
		assertEquals(0.s, 5.s - 5.s)
	}
	
	@Test
	fun testSubtractionWithInt() {
		assertEquals(2.s, 5.s - 3)
		assertEquals(-2.s, 3 - 5.s)
	}
	
	@Test
	fun testSubtractionWithLong() {
		assertEquals(2.s, 5.s - 3L)
		assertEquals(-2.s, 3L - 5.s)
	}
	
	@Test
	fun testSubtractionOverflow() {
		assertFailsWith<ArithmeticException> {
			Sint.MIN_VALUE - 1.s
		}
		assertFailsWith<ArithmeticException> {
			Sint.MAX_VALUE - (-1).s
		}
	}
	
	@Test
	fun testMultiplication() {
		assertEquals(6.s, 2.s * 3.s)
		assertEquals(-6.s, 2.s * -3.s)
		assertEquals(0.s, 0.s * 100.s)
	}
	
	@Test
	fun testMultiplicationWithInt() {
		assertEquals(6.s, 2.s * 3)
		assertEquals(6.s, 2 * 3.s)
	}
	
	@Test
	fun testMultiplicationWithLong() {
		assertEquals(6.s, 2.s * 3L)
		assertEquals(6.s, 2L * 3.s)
	}
	
	@Test
	fun testMultiplicationOverflow() {
		assertFailsWith<ArithmeticException> {
			Sint.MAX_VALUE * 2.s
		}
	}
	
	@Test
	fun testDivision() {
		assertEquals(2.s, 6.s / 3.s)
		assertEquals(-2.s, 6.s / -3.s)
		assertEquals(0.s, 2.s / 5.s)
	}
	
	@Test
	fun testDivisionWithInt() {
		assertEquals(2.s, 6.s / 3)
		assertEquals(2.s, 6 / 3.s)
	}
	
	@Test
	fun testDivisionWithLong() {
		assertEquals(2.s, 6.s / 3L)
		assertEquals(2.s, 6L / 3.s)
	}
	
	@Test
	fun testRemainder() {
		assertEquals(1.s, 7.s % 3.s)
		assertEquals(2.s, 5.s % 3.s)
		assertEquals(0.s, 6.s % 3.s)
	}
	
	@Test
	fun testRemainderWithInt() {
		assertEquals(1.s, 7.s % 3)
		assertEquals(1.s, 7 % 3.s)
	}
	
	@Test
	fun testRemainderWithLong() {
		assertEquals(1.s, 7.s % 3L)
		assertEquals(1.s, 7L % 3.s)
	}
	
	@Test
	fun testUnaryMinus() {
		assertEquals(-5.s, (-5).s)
		assertEquals(5.s, -(-5).s)
		assertEquals(0.s, -0.s)
	}
	
	@Test
	fun testUnaryMinusOverflow() {
		assertFailsWith<ArithmeticException> {
			-Sint.MIN_VALUE
		}
	}
	
	@Test
	fun testIncrement() {
		var x = 5.s
		assertEquals(6.s, ++x)
		assertEquals(6.s, x)
		
		var y = 10.s
		assertEquals(10.s, y++)
		assertEquals(11.s, y)
	}
	
	@Test
	fun testIncrementOverflow() {
		assertFailsWith<ArithmeticException> {
			var x = Sint.MAX_VALUE
			++x
		}
	}
	
	@Test
	fun testDecrement() {
		var x = 5.s
		assertEquals(4.s, --x)
		assertEquals(4.s, x)
		
		var y = 10.s
		assertEquals(10.s, y--)
		assertEquals(9.s, y)
	}
	
	@Test
	fun testDecrementOverflow() {
		assertFailsWith<ArithmeticException> {
			var x = Sint.MIN_VALUE
			--x
		}
	}
	
	@Test
	fun testComparison() {
		assertTrue(5.s > 3.s)
		assertTrue(3.s < 5.s)
		assertTrue(5.s >= 5.s)
		assertTrue(5.s <= 5.s)
		assertTrue(5.s == 5.s)
		assertFalse(5.s == 3.s)
	}
	
	@Test
	fun testComparisonWithInt() {
		assertTrue(5.s > 3)
		assertTrue(3 < 5.s)
		assertTrue(5.s >= 5)
		assertTrue(5 <= 5.s)
	}
	
	@Test
	fun testComparisonWithLong() {
		assertTrue(5.s > 3L)
		assertTrue(3L < 5.s)
		assertTrue(5.s >= 5L)
		assertTrue(5L <= 5.s)
	}
	
	@Test
	fun testSign() {
		assertEquals(1.s, 5.s.sign())
		assertEquals(-1.s, (-5).s.sign())
		assertEquals(0.s, 0.s.sign())
	}
	
	@Test
	fun testBitwiseShiftLeft() {
		assertEquals(8.s, 2.s shl 2.s)
		assertEquals(4.s, 1.s shl 2.s)
		assertEquals(0.s, 0.s shl 5.s)
	}
	
	@Test
	fun testBitwiseShiftRight() {
		assertEquals(2.s, 8.s shr 2.s)
		assertEquals(1.s, 4.s shr 2.s)
		assertEquals(-2.s, -8.s shr 2.s)
	}
	
	@Test
	fun testBitwiseUnsignedShiftRight() {
		assertEquals(2.s, 8.s ushr 2.s)
		assertEquals(0xCAFE_BABE_UL.s, 0xCAFE_BABE_F00D_BEEF_UL.toLong().s ushr 32.s)
	}
	
	@Test
	fun testBitwiseAnd() {
		assertEquals(0.s, 0b1010.s and 0b0101.s)
		assertEquals(0b1000.s, 0b1010.s and 0b1100.s)
	}
	
	@Test
	fun testBitwiseOr() {
		assertEquals(0b1111.s, 0b1010.s or 0b0101.s)
		assertEquals(0b1110.s, 0b1010.s or 0b1100.s)
	}
	
	@Test
	fun testBitwiseXor() {
		assertEquals(0b1111.s, 0b1010.s xor 0b0101.s)
		assertEquals(0b0110.s, 0b1010.s xor 0b1100.s)
	}
	
	@Test
	fun testBitwiseInv() {
		assertEquals((-1).s, 0.s.inv())
		assertEquals(0.s, (-1).s.inv())
		assertEquals((-6).s, 5.s.inv())
	}
	
	@Test
	fun testToString() {
		assertEquals("42", 42.s.toString())
		assertEquals("-123", (-123).s.toString())
		assertEquals("0", 0.s.toString())
	}
	
	@Test
	fun testConstants() {
		assertEquals(0.s, Sint.ZERO)
		assertEquals(1.s, Sint.ONE)
		assertEquals(Long.MAX_VALUE, Sint.MAX_VALUE.l)
		assertEquals(Long.MIN_VALUE, Sint.MIN_VALUE.l)
		assertEquals((-100_000_000_000_000_000L).s, Sint.NEG_MEGA)
		assertEquals(100_000_000_000_000_000L.s, Sint.POS_MEGA)
	}
	
	@Test
	fun testToBigInteger() {
		assertEquals(42.toBigInteger(), 42.s.toBigInteger())
		assertEquals((-123).toBigInteger(), (-123).s.toBigInteger())
	}
	
	@Test
	fun testIterableConversion() {
		val ints = listOf(1, 2, 3)
		val sints = ints.s
		assertEquals(listOf(1.s, 2.s, 3.s), sints)
		
		val longs = listOf(1L, 2L, 3L)
		val sintsFromLong = longs.s
		assertEquals(listOf(1.s, 2.s, 3.s), sintsFromLong)
	}
	
	@Test
	fun testNestedIterableConversion() {
		val nested = listOf(listOf(1, 2), listOf(3, 4))
		val converted = nested.s
		assertEquals(listOf(listOf(1.s, 2.s), listOf(3.s, 4.s)), converted)
	}
	
	@Test
	fun testCoerceIn() {
		assertEquals(5.s, 5.s.coerceIn(1.s, 10.s))
		assertEquals(1.s, 0.s.coerceIn(1.s, 10.s))
		assertEquals(10.s, 15.s.coerceIn(1.s, 10.s))
	}
	
	@Test
	fun testCoerceInMixedTypes() {
		assertEquals(5.s, 5.s.coerceIn(1, 10))
		assertEquals(5.s, 5.coerceIn(1.s, 10.s))
	}
	
	@Test
	fun testCoerceAtLeast() {
		assertEquals(10.s, 5.s.coerceAtLeast(10.s))
		assertEquals(15.s, 15.s.coerceAtLeast(10.s))
	}
	
	@Test
	fun testCoerceAtMost() {
		assertEquals(5.s, 5.s.coerceAtMost(10.s))
		assertEquals(10.s, 15.s.coerceAtMost(10.s))
	}
	
	@Test
	fun testListAccess() {
		val list = listOf("a", "b", "c")
		assertEquals("a", list[0.s])
		assertEquals("b", list[1.s])
		assertEquals("c", list[2.s])
	}
	
	@Test
	fun testMutableListSet() {
		val list = mutableListOf("a", "b", "c")
		list[1.s] = "x"
		assertEquals("x", list[1])
	}
	
	@Test
	fun testArrayAccess() {
		val array = arrayOf("a", "b", "c")
		assertEquals("a", array[0.s])
		assertEquals("b", array[1.s])
		assertEquals("c", array[2.s])
	}
	
	@Test
	fun testArraySet() {
		val array = arrayOf("a", "b", "c")
		array[1.s] = "x"
		assertEquals("x", array[1])
	}
	
	@Test
	fun testStringAccess() {
		val str = "hello"
		assertEquals('h', str[0.s])
		assertEquals('e', str[1.s])
		assertEquals('o', str[4.s])
	}
	
	@Test
	fun testRepeat() {
		var count = 0
		repeat(5.s) { count++ }
		assertEquals(5, count)
		
		val indices = mutableListOf<Sint>()
		repeat(3.s) { indices.add(it) }
		assertEquals(listOf(0.s, 1.s, 2.s), indices)
	}
	
	@Test
	fun testMod() {
		assertEquals(2L, mod(7.s, 5.s).l)
		assertEquals(3L, mod(-7.s, 5.s).l) // floor mod
		assertEquals(0L, mod(10.s, 5.s).l)
	}
	
	@Test
	fun testModInfix() {
		assertEquals(2.s, 7.s mod 5.s)
		assertEquals(3.s, -7.s mod 5.s)
	}
	
	@Test
	fun testSum() {
		val list = listOf(1.s, 2.s, 3.s, 4.s, 5.s)
		assertEquals(15.s, list.sum())
		
		val empty = emptyList<Sint>()
		assertEquals(0.s, empty.sum())
	}
	
	@Test
	fun testSumOf() {
		val list = listOf("a", "bb", "ccc")
		assertEquals(6.s, list.sumOf { it.length.s })
	}
	
	@Test
	fun testCumSum() {
		val list = listOf(1.s, 2.s, 3.s, 4.s)
		assertEquals(listOf(1.s, 3.s, 6.s, 10.s), list.cumSum())
	}
	
	@Test
	fun testCumSumWithInitial() {
		val list = listOf(1.s, 2.s, 3.s)
		assertEquals(listOf(10.s, 11.s, 13.s, 16.s), list.cumSum(10.s))
	}
	
	@Test
	fun testAbs() {
		assertEquals(5.s, abs(5.s))
		assertEquals(5.s, abs(-5.s))
		assertEquals(0.s, abs(0.s))
	}
	
	@Test
	fun testAbsExtension() {
		assertEquals(5.s, 5.s.abs())
		assertEquals(5.s, (-5).s.abs())
	}
	
	@Test
	fun testRangeConversion() {
		val intRange = 1..10
		val sintRange = intRange.s
		assertEquals(1.s, sintRange.first)
		assertEquals(10.s, sintRange.last)
		
		val longRange = 1L..10L
		val sintRangeFromLong = longRange.s
		assertEquals(1.s, sintRangeFromLong.first)
		assertEquals(10.s, sintRangeFromLong.last)
	}
	
	@Test
	fun testPow() {
		assertEquals(8.s, 2.s.pow(3.s))
		assertEquals(1.s, 5.s.pow(0.s))
		assertEquals(5.s, 5.s.pow(1.s))
		assertEquals(0.s, 0.s.pow(5.s))
		assertEquals(16.s, 2.s.pow(4))
	}
	
	@Test
	fun testPowNegativeExponent() {
		assertFailsWith<ArithmeticException> {
			2.s.pow((-1).s)
		}
	}
	
	@Test
	fun testPowMod() {
		assertEquals(1.s, 2.s.powMod(3.s, 7.s))
		assertEquals(4.s, 2.s.powMod(2.s, 5.s))
		assertEquals(0.s, 10.s.powMod(5.s, 5.s))
	}
	
	@Test
	fun testFloorDiv() {
		assertEquals(2.s, 7.s.floorDiv(3.s))
		assertEquals((-3).s, (-7).s.floorDiv(3.s)) // floor division
		assertEquals((-3).s, 7.s.floorDiv((-3).s))
	}
	
	@Test
	fun testModInv() {
		// 3 * 5 = 15 ≡ 1 (mod 7)
		assertEquals(5.s, 3.s.modInv(7.s))
		
		// verify: (3 * modInv) mod 7 = 1
		val inv = 3.s.modInv(7.s)
		assertEquals(1.s, (3.s * inv) mod 7.s)
	}
	
	@Test
	fun testIsZero() {
		assertTrue(0.s.isZero())
		assertFalse(1.s.isZero())
		assertFalse((-1).s.isZero())
	}
	
	@Test
	fun testListIdx() {
		val list = listOf("a", "b", "c")
		val idx = list.idx()
		assertEquals(0.s, idx.first)
		assertEquals(2.s, idx.last)
	}
	
	@Test
	fun testListLastIdx() {
		val list = listOf("a", "b", "c")
		assertEquals(2.s, list.lastIdx)
		
		val single = listOf("x")
		assertEquals(0.s, single.lastIdx)
	}
	
	@Test
	fun testArrayIdx() {
		val array = arrayOf("a", "b", "c")
		val idx = array.idx()
		assertEquals(0.s, idx.first)
		assertEquals(2.s, idx.last)
	}
	
	@Test
	fun testContainsInCollection() {
		val sintList = listOf(1.s, 2.s, 3.s)
		assertTrue(sintList.contains(2))
		assertTrue(sintList.contains(2L))
		assertFalse(sintList.contains(5))
		
		val intList = listOf(1, 2, 3)
		assertTrue(intList.contains(2.s))
	}
	
	@Test
	fun testRemWithRange() {
		val range = 1..10
		assertEquals(5L, (15.s % range).l)
		assertEquals(1L, (1.s % range).l)
		assertEquals(10L, (10.s % range).l)
	}
}
