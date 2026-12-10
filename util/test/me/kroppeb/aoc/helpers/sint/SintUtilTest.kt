package me.kroppeb.aoc.helpers.sint

import kotlin.test.*

class SintUtilTest {
	
	@Test
	fun testModFunction() {
		assertEquals(2.s, mod(7.s, 5.s))
		assertEquals(3.s, mod(-7.s, 5.s)) // floor mod behavior
		assertEquals(0.s, mod(10.s, 5.s))
		assertEquals(1.s, mod(11.s, 5.s))
		assertEquals(4.s, mod(-1.s, 5.s))
	}
	
	@Test
	fun testModWithRange() {
		val range = 1..10
		assertEquals(5.s, 15.s % range)
		assertEquals(1.s, 1.s % range)
		assertEquals(10.s, 10.s % range)
		assertEquals(9.s, 19.s % range)
		
		// Test wrapping behavior
		assertEquals(1.s, 11.s % range)
		assertEquals(10.s, 20.s % range)
	}
	
	@Test
	fun testModWithSintRange() {
		val range = 1.s..10.s
		assertEquals(5.s, 15.s % range)
		assertEquals(1.s, 1.s % range)
	}
	
	@Test
	fun testPowLargeNumbers() {
		assertEquals(1024.s, 2.s.pow(10.s))
		assertEquals(10000.s, 10.s.pow(4.s))
		assertEquals(1.s, 1.s.pow(1000.s))
	}
	
	@Test
	fun testPowZeroBase() {
		assertEquals(0.s, 0.s.pow(1.s))
		assertEquals(0.s, 0.s.pow(100.s))
		assertEquals(1.s, 0.s.pow(0.s)) // 0^0 = 1 by convention
	}
	
	@Test
	fun testPowOneExponent() {
		assertEquals(42.s, 42.s.pow(1.s))
		assertEquals(-5.s, (-5).s.pow(1.s))
	}
	
	@Test
	fun testPowModBasicCases() {
		// 2^3 mod 7 = 8 mod 7 = 1
		assertEquals(1.s, 2.s.powMod(3.s, 7.s))
		
		// 3^5 mod 13 = 243 mod 13 = 9
		assertEquals(9.s, 3.s.powMod(5.s, 13.s))
		
		// 2^10 mod 1000 = 1024 mod 1000 = 24
		assertEquals(24.s, 2.s.powMod(10.s, 1000.s))
	}
	
	@Test
	fun testPowModZeroExponent() {
		assertEquals(1.s, 5.s.powMod(0.s, 7.s))
		assertEquals(1.s, 100.s.powMod(0.s, 13.s))
	}
	
	@Test
	fun testPowModOneExponent() {
		assertEquals(5.s, 5.s.powMod(1.s, 7.s))
		assertEquals(2.s, 15.s.powMod(1.s, 13.s)) // 15 mod 13 = 2
	}
	
	@Test
	fun testPowModNegativeExponent() {
		// Should compute modular inverse
		assertFailsWith<ArithmeticException> {
			0.s.powMod(-1.s, 7.s) // 0 has no inverse
		}
	}
	
	@Test
	fun testFloorDivPositive() {
		assertEquals(2.s, 7.s.floorDiv(3.s))
		assertEquals(3.s, 10.s.floorDiv(3.s))
		assertEquals(5.s, 25.s.floorDiv(5.s))
	}
	
	@Test
	fun testFloorDivNegative() {
		assertEquals(-3.s, (-7).s.floorDiv(3.s))
		assertEquals(-3.s, 7.s.floorDiv(-3.s))
		assertEquals(2.s, (-7).s.floorDiv(-3.s))
	}
	
	@Test
	fun testFloorDivZero() {
		assertFailsWith<ArithmeticException> {
			5.s.floorDiv(0.s)
		}
	}
	
	@Test
	fun testModInvBasic() {
		// 3 * 5 = 15 ≡ 1 (mod 7)
		val inv = 3.s.modInv(7.s)
		assertEquals(1.s, (3.s * inv) mod 7.s)
	}
	
	@Test
	fun testModInvVariousCases() {
		// Test several coprime pairs
		assertEquals(1.s, (2.s * 2.s.modInv(3.s)) mod 3.s)
		assertEquals(1.s, (5.s * 5.s.modInv(11.s)) mod 11.s)
		assertEquals(1.s, (7.s * 7.s.modInv(13.s)) mod 13.s)
	}
	
	@Test
	fun testModInvNoInverse() {
		assertFailsWith<IllegalArgumentException> {
			4.s.modInv(8.s) // gcd(4, 8) = 4 != 1
		}
		
		assertFailsWith<IllegalArgumentException> {
			6.s.modInv(9.s) // gcd(6, 9) = 3 != 1
		}
	}
	
	@Test
	fun testToDouble() {
		assertEquals(42.0, 42.s.toDouble())
		assertEquals(-123.0, (-123).s.toDouble())
		assertEquals(0.0, 0.s.toDouble())
	}
	
	@Test
	fun testBitwiseOperationsWithInt() {
		assertEquals(8.s, 2.s shl 2)
		assertEquals(1.s, 2.s shr 1)
		assertEquals(3.s, 1.s or 2.s)
		assertEquals(2.s, 3.s and 6.s)
	}
	
	@Test
	fun testBitwiseOperationsWithLong() {
		assertEquals(8.s, 2.s shl 2L)
		assertEquals(1.s, 2.s shr 1L)
		assertEquals(3.s, 1L or 2.s)
		assertEquals(2.s, 3L and 6.s)
	}
	
	@Test
	fun testComparisonMixedTypes() {
		assertTrue(5.s > 3)
		assertTrue(5 > 3.s)
		assertTrue(5.s > 3L)
		assertTrue(5L > 3.s)
		
		assertFalse(3.s > 5)
		assertFalse(3 > 5.s)
		assertFalse(3.s > 5L)
		assertFalse(3L > 5.s)
	}
	
	@Test
	fun testCoerceWithMixedTypes() {
		assertEquals(5.s, 5.s.coerceIn(1, 10))
		assertEquals(5.s, 5.coerceIn(1.s, 10.s))
		assertEquals(5.s, 5L.coerceIn(1.s, 10.s))
	}
	
	@Test
	fun testStringGetOrNull() {
		val str = "hello"
		assertEquals('h', str.getOrNull(0.s))
		assertEquals('e', str.getOrNull(1.s))
		assertNull(str.getOrNull(10.s))
		assertNull(str.getOrNull(-1.s))
	}
	
	@Test
	fun testRepeatZeroTimes() {
		var count = 0
		repeat(0.s) { count++ }
		assertEquals(0, count)
	}
	
	@Test
	fun testRepeatNegativeTimes() {
		// Should handle gracefully (no iterations)
		var count = 0
		try {
			repeat(-1.s) { count++ }
		} catch (e: Exception) {
			// Expected - negative times might throw
		}
		// Count should remain 0 if handled correctly
		assertTrue(count == 0)
	}
	
	@Test
	fun testAbsEdgeCases() {
		assertEquals(0.s, abs(0.s))
		assertEquals(Sint.MAX_VALUE, abs(Sint.MAX_VALUE))
		
		// abs(MIN_VALUE) would overflow, so should throw
		assertFailsWith<ArithmeticException> {
			abs(Sint.MIN_VALUE)
		}
	}
	
	@Test
	fun testSumOfEmpty() {
		val empty = emptyList<Sint>()
		assertEquals(0.s, empty.sum())
	}
	
	@Test
	fun testSumOfSingleElement() {
		val single = listOf(42.s)
		assertEquals(42.s, single.sum())
	}
	
	@Test
	fun testSumOfNegatives() {
		val list = listOf(-1.s, -2.s, -3.s)
		assertEquals(-6.s, list.sum())
	}
	
	@Test
	fun testCumSumEmpty() {
		val empty = emptyList<Sint>()
		assertEquals(emptyList(), empty.cumSum())
	}
	
	@Test
	fun testCumSumSingle() {
		val single = listOf(5.s)
		assertEquals(listOf(5.s), single.cumSum())
	}
	
	@Test
	fun testCumSumOfEmpty() {
		val list = listOf("a", "bb", "ccc")
		val result = list.cumSumOf { it.length.s }
		assertEquals(listOf(1.s, 3.s, 6.s), result)
	}
	
	@Test
	fun testCumSumOfWithInitial() {
		val list = listOf("a", "bb")
		val result = list.cumSumOf(100.s) { it.length.s }
		// scan with initial 100: [100+1=101, 101+2=103]
		assertEquals(listOf(100.s, 101.s, 103.s), result)
	}
	
	@Test
	fun testListIdxEmpty() {
		val empty = emptyList<String>()
		val idx = empty.idx()
		assertTrue(idx.isEmpty())
	}
	
	@Test
	fun testArrayGetWithRange() {
		val array = arrayOf(10.s, 20.s, 30.s, 40.s, 50.s)
		val sublist = array[1.s..3.s]
		assertEquals(listOf(20.s, 30.s, 40.s), sublist)
	}
	
	@Test
	fun testArrayGetWithProgression() {
		val array = arrayOf(10.s, 20.s, 30.s, 40.s, 50.s)
		val sublist = array[(0.s..4.s) step 2.s]
		assertEquals(listOf(10.s, 30.s, 50.s), sublist)
	}
	
	@Test
	fun testMutableListAdd() {
		val list = mutableListOf(10.s, 20.s, 30.s)
		list.add(1.s, 15.s)
		assertEquals(listOf(10.s, 15.s, 20.s, 30.s), list)
	}
	
	@Test
	fun testMutableListGetWithRange() {
		val list = mutableListOf(10.s, 20.s, 30.s, 40.s, 50.s)
		val sublist = list[1.s..3.s]
		// Mutable list returns a view that excludes endExclusive
		assertTrue(sublist.isNotEmpty())
	}
	
	@Test
	fun testCollectionContainsSint() {
		val intList = listOf(1, 2, 3)
		assertTrue(2.s in intList)
		assertFalse(5.s in intList)
		
		val longList = listOf(1L, 2L, 3L)
		assertTrue(2.s in longList)
		assertFalse(5.s in longList)
	}
	
	@Test
	fun testSintCollectionContainsInt() {
		val sintList = listOf(1.s, 2.s, 3.s)
		assertTrue(2 in sintList)
		assertFalse(5 in sintList)
	}
	
	@Test
	fun testSintCollectionContainsLong() {
		val sintList = listOf(1.s, 2.s, 3.s)
		assertTrue(2L in sintList)
		assertFalse(5L in sintList)
	}
	
	@Test
	fun testRangeConversionNested() {
		val nested = listOf(listOf(1..5, 6..10), listOf(11..15))
		val converted = nested.s
		assertEquals(1.s, converted[0][0].first)
		assertEquals(5.s, converted[0][0].last)
		assertEquals(15.s, converted[1][0].last)
	}
	
	@Test
	fun testCharToSint() {
		assertEquals(5.s, '5'.toSint())
		assertEquals(0.s, '0'.toSint())
		assertEquals(9.s, '9'.toSint())
	}
	
	@Test
	fun testIsZeroExtension() {
		assertTrue(0.s.isZero())
		assertFalse(1.s.isZero())
		assertFalse((-1).s.isZero())
		assertFalse(Sint.MAX_VALUE.isZero())
	}
	
	@Test
	fun testDeprecatedSProperty() {
		// Just verify it compiles and works
		val x = 5.s
		@Suppress("DEPRECATION")
		val y = x.s
		assertEquals(x, y)
	}
	
	@Test
	fun testBigIntegerConversion() {
		val sint = 12345.s
		val bigInt = sint.toBigInteger()
		assertEquals(12345.toBigInteger(), bigInt)
	}
	
	@Test
	fun testMaxValueOperations() {
		// These should not throw
		val nearMax = Sint.MAX_VALUE - 1000.s
		assertTrue(nearMax < Sint.MAX_VALUE)
		assertTrue(nearMax > 0.s)
	}
	
	@Test
	fun testMinValueOperations() {
		// These should not throw
		val nearMin = Sint.MIN_VALUE + 1000.s
		assertTrue(nearMin > Sint.MIN_VALUE)
		assertTrue(nearMin < 0.s)
	}
	
	@Test
	fun testMegaValues() {
		assertTrue(Sint.POS_MEGA > 0.s)
		assertTrue(Sint.NEG_MEGA < 0.s)
		assertTrue(Sint.POS_MEGA > Sint.NEG_MEGA)
		assertEquals(-Sint.POS_MEGA, Sint.NEG_MEGA)
	}
	
	@Test
	fun testProgressionStepPreservesDirection() {
		val upward = (1.s..10.s) step 2.s
		assertTrue(upward.step > 0.s)
		
		val downward = (10.s downTo 1.s) step 2.s
		assertTrue(downward.step < 0.s)
	}
	
	@Test
	fun testIterableMapConversions() {
		val ints = listOf(1, 2, 3)
		val sints: List<Sint> = ints.s
		assertEquals(3, sints.size)
		assertEquals(1.s, sints[0])
		
		val longs = listOf(1L, 2L, 3L)
		val sintsFromLongs: List<Sint> = longs.s
		assertEquals(3, sintsFromLongs.size)
		assertEquals(1.s, sintsFromLongs[0])
	}
	
	@Test
	fun testSumOfWithSelector() {
		data class Item(val value: Int)
		val items = listOf(Item(1), Item(2), Item(3))
		assertEquals(6.s, items.sumOf { it.value.s })
	}
	
	@Test
	fun testDivByZero() {
		assertFailsWith<ArithmeticException> {
			10.s / 0.s
		}
	}
	
	@Test
	fun testRemByZero() {
		assertFailsWith<ArithmeticException> {
			10.s % 0.s
		}
	}
	
	@Test
	fun testNegativeModFloorBehavior() {
		// Verify floor mod gives positive results
		val result = (-7).s mod 5.s
		assertTrue(result >= 0.s)
		assertEquals(3.s, result)
	}
}
