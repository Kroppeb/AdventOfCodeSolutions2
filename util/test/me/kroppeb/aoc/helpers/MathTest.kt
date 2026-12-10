package me.kroppeb.aoc.helpers

import me.kroppeb.aoc.helpers.sint.Sint
import me.kroppeb.aoc.helpers.sint.s
import me.kroppeb.aoc.helpers.sint.rangeTo
import kotlin.test.*

class MathTest {
	
	// ========== GCD Tests ==========
	
	@Test
	fun testGcdBasic() {
		assertEquals(5.s, gcd(10.s, 15.s))
		assertEquals(1.s, gcd(7.s, 13.s))
		assertEquals(12.s, gcd(48.s, 180.s))
	}
	
	@Test
	fun testGcdWithZero() {
		assertEquals(5.s, gcd(0.s, 5.s))
		assertEquals(5.s, gcd(5.s, 0.s))
		assertEquals(0.s, gcd(0.s, 0.s))
	}
	
	@Test
	fun testGcdNegative() {
		assertEquals(5.s, gcd((-10).s, 15.s))
		assertEquals(5.s, gcd(10.s, (-15).s))
		assertEquals(5.s, gcd((-10).s, (-15).s))
	}
	
	@Test
	fun testGcdIterable() {
		assertEquals(5.s, listOf(10.s, 15.s, 20.s).gcd())
		assertEquals(1.s, listOf(7.s, 11.s, 13.s).gcd())
		assertEquals(6.s, listOf(12.s, 18.s, 24.s).gcd())
	}
	
	@Test
	fun testGcdVararg() {
		assertEquals(5.s, gcd(10.s, 15.s, 20.s))
		assertEquals(1.s, gcd(7.s, 11.s, 13.s))
		assertEquals(6.s, gcd(12.s, 18.s, 24.s))
	}
	
	// ========== EGCD Tests ==========
	
	@Test
	fun testEgcdBasic() {
		val (g, x, y) = egcd(10.s, 15.s)
		assertEquals(5.s, g)
		// Verify: 10*x + 15*y = gcd(10, 15) = 5
		assertEquals(g, 10.s * x + 15.s * y)
	}
	
	@Test
	fun testEgcdCoprime() {
		val (g, x, y) = egcd(7.s, 13.s)
		assertEquals(1.s, g)
		assertEquals(g, 7.s * x + 13.s * y)
	}
	
	@Test
	fun testEgcdWithZero() {
		val (g, x, y) = egcd(0.s, 5.s)
		assertEquals(5.s, g)
		assertEquals(0.s, x)
		assertEquals(1.s, y)
	}
	
	@Test
	fun testEgcdLargeNumbers() {
		val (g, x, y) = egcd(48.s, 180.s)
		assertEquals(12.s, g)
		assertEquals(g, 48.s * x + 180.s * y)
	}
	
	// ========== LCM Tests ==========
	
	@Test
	fun testLcmBasic() {
		assertEquals(30.s, lcm(10.s, 15.s))
		assertEquals(91.s, lcm(7.s, 13.s))
		assertEquals(720.s, lcm(48.s, 180.s))
	}
	
	@Test
	fun testLcmWithOne() {
		assertEquals(5.s, lcm(1.s, 5.s))
		assertEquals(5.s, lcm(5.s, 1.s))
	}
	
	@Test
	fun testLcmIdentical() {
		assertEquals(5.s, lcm(5.s, 5.s))
		assertEquals(42.s, lcm(42.s, 42.s))
	}
	
	@Test
	fun testLcmIterable() {
		assertEquals(60.s, listOf(10.s, 15.s, 20.s).lcm())
		assertEquals(1001.s, listOf(7.s, 11.s, 13.s).lcm())
	}
	
	@Test
	fun testLcmVararg() {
		assertEquals(60.s, lcm(10.s, 15.s, 20.s))
		assertEquals(1001.s, lcm(7.s, 11.s, 13.s))
	}
	
	// ========== allMin/allMax Tests ==========
	
	@Test
	fun testAllMin() {
		assertEquals(listOf(1.s, 1.s), listOf(1.s, 2.s, 3.s, 1.s).allMin())
		assertEquals(listOf(5.s), listOf(5.s, 6.s, 7.s).allMin())
		assertEquals(emptyList(), emptyList<Sint>().allMin())
	}
	
	@Test
	fun testAllMax() {
		assertEquals(listOf(5.s, 5.s), listOf(1.s, 5.s, 3.s, 5.s).allMax())
		assertEquals(listOf(7.s), listOf(5.s, 6.s, 7.s).allMax())
		assertEquals(emptyList(), emptyList<Sint>().allMax())
	}
	
	@Test
	fun testAllMinBy() {
		data class Item(val id: Int, val value: Sint)
		val items = listOf(Item(1, 10.s), Item(2, 5.s), Item(3, 5.s), Item(4, 20.s))
		val result = items.allMinBy { it.value }
		assertEquals(2, result.size)
		assertTrue(result.all { it.value == 5.s })
	}
	
	@Test
	fun testAllMaxBy() {
		data class Item(val id: Int, val value: Sint)
		val items = listOf(Item(1, 10.s), Item(2, 20.s), Item(3, 5.s), Item(4, 20.s))
		val result = items.allMaxBy { it.value }
		assertEquals(2, result.size)
		assertTrue(result.all { it.value == 20.s })
	}
	
	@Test
	fun testAllMinOf() {
		data class Item(val value: Sint)
		val items = listOf(Item(10.s), Item(5.s), Item(5.s), Item(20.s))
		assertEquals(listOf(5.s, 5.s), items.allMinOf { it.value })
	}
	
	@Test
	fun testAllMaxOf() {
		data class Item(val value: Sint)
		val items = listOf(Item(10.s), Item(20.s), Item(5.s), Item(20.s))
		assertEquals(listOf(20.s, 20.s), items.allMaxOf { it.value })
	}
	
	@Test
	fun testMapAllMinBy() {
		val map = mapOf(1 to 10.s, 2 to 5.s, 3 to 5.s, 4 to 20.s)
		val result = map.allMinBy { it.value }
		assertEquals(2, result.size)
		assertTrue(result.all { it.value == 5.s })
	}
	
	@Test
	fun testMapAllMaxBy() {
		val map = mapOf(1 to 10.s, 2 to 20.s, 3 to 5.s, 4 to 20.s)
		val result = map.allMaxBy { it.value }
		assertEquals(2, result.size)
		assertTrue(result.all { it.value == 20.s })
	}
	
	// ========== minMax Tests ==========
	
	@Test
	fun testMinMaxIterable() {
		val (min, max) = listOf(5.s, 2.s, 8.s, 1.s, 9.s).minMax()
		assertEquals(1.s, min)
		assertEquals(9.s, max)
	}
	
	@Test
	fun testMinMaxVararg() {
		val (min, max) = minMax(5.s, 2.s, 8.s, 1.s, 9.s)
		assertEquals(1.s, min)
		assertEquals(9.s, max)
	}
	
	@Test
	fun testMinMaxSingleElement() {
		val (min, max) = listOf(42.s).minMax()
		assertEquals(42.s, min)
		assertEquals(42.s, max)
	}
	
	// ========== minMaxRange Tests ==========
	
	@Test
	fun testMinMaxRangeIterable() {
		val range = listOf(5.s, 2.s, 8.s, 1.s, 9.s).minMaxRange()
		assertEquals(1..9.s, range)
	}
	
	@Test
	fun testMinMaxRangeVararg() {
		val range = minMaxRange(5.s, 2.s, 8.s, 1.s, 9.s)
		assertEquals(1.s, range.first)
		assertEquals(9.s, range.last)
	}
	
	@Test
	fun testMinMaxRangeArray() {
		val range = arrayOf(5.s, 2.s, 8.s, 1.s, 9.s).minMaxRange()
		assertEquals(1.s, range.first)
		assertEquals(9.s, range.last)
	}
	
	@Test
	fun testMinMaxRangeOf() {
		data class Item(val value: Sint)
		val items = listOf(Item(5.s), Item(2.s), Item(8.s), Item(1.s), Item(9.s))
		val range = items.minMaxRangeOf { it.value }
		assertEquals(1.s, range.first)
		assertEquals(9.s, range.last)
	}
	
	// ========== divBy Tests ==========
	
	@Test
	fun testDivByTrue() {
		assertTrue(10.s divBy 2.s)
		assertTrue(15.s divBy 3.s)
		assertTrue(100.s divBy 10.s)
	}
	
	@Test
	fun testDivByFalse() {
		assertFalse(10.s divBy 3.s)
		assertFalse(15.s divBy 4.s)
		assertFalse(100.s divBy 7.s)
	}
	
	@Test
	fun testDivByWithZero() {
		assertTrue(0.s divBy 5.s)
		assertTrue(0.s divBy 1.s)
	}
	
	@Test
	fun testDivByOne() {
		assertTrue(10.s divBy 1.s)
		assertTrue((-5).s divBy 1.s)
	}
	
	@Test
	fun testDivByNegative() {
		assertTrue(10.s divBy (-2).s)
		assertTrue((-15).s divBy 3.s)
		assertTrue((-15).s divBy (-3).s)
	}
	
	@Test
	fun testDivByMixedTypes() {
		assertTrue(10.s divBy 2)
		assertTrue(10.s divBy 2L)
		assertTrue(15 divBy 3.s)
		assertTrue(15L divBy 3.s)
	}
	
	// ========== primeFactors Tests (Int only) ==========
	
	@Test
	fun testPrimeFactorsSmallPrimes() {
		assertEquals(listOf(2 to 1), 2.primeFactors())
		assertEquals(listOf(3 to 1), 3.primeFactors())
		assertEquals(listOf(5 to 1), 5.primeFactors())
		assertEquals(listOf(7 to 1), 7.primeFactors())
	}
	
	@Test
	fun testPrimeFactorsPowers() {
		assertEquals(listOf(2 to 3), 8.primeFactors())
		assertEquals(listOf(3 to 2), 9.primeFactors())
		assertEquals(listOf(2 to 4, 5 to 2), 400.primeFactors())
	}
	
	@Test
	fun testPrimeFactorsComposite() {
		assertEquals(listOf(2 to 1, 3 to 1), 6.primeFactors())
		assertEquals(listOf(2 to 2, 3 to 1, 5 to 1), 60.primeFactors())
		assertEquals(listOf(2 to 3, 3 to 2, 5 to 1), 360.primeFactors())
	}
	
	@Test
	fun testPrimeFactorsOne() {
		assertEquals(emptyList(), 1.primeFactors())
	}
	
	// ========== allDivisors Tests (Int only) ==========
	
	@Test
	fun testAllDivisorsSmall() {
		assertEquals(listOf(1, 2), 2.allDivisors().sorted())
		assertEquals(listOf(1, 2, 4), 4.allDivisors().sorted())
		assertEquals(listOf(1, 2, 3, 6), 6.allDivisors().sorted())
	}
	
	@Test
	fun testAllDivisorsPerfectSquare() {
		val divisors = 9.allDivisors().sorted()
		assertEquals(listOf(1, 3, 9), divisors)
	}
	
	@Test
	fun testAllDivisorsLarger() {
		val divisors = 12.allDivisors().sorted()
		assertEquals(listOf(1, 2, 3, 4, 6, 12), divisors)
		
		val divisors24 = 24.allDivisors().sorted()
		assertEquals(listOf(1, 2, 3, 4, 6, 8, 12, 24), divisors24)
	}
	
	@Test
	fun testAllDivisorsOne() {
		assertEquals(listOf(1), 1.allDivisors())
	}
	
	@Test
	fun testAllDivisorsPrime() {
		assertEquals(listOf(1, 7), 7.allDivisors().sorted())
		assertEquals(listOf(1, 13), 13.allDivisors().sorted())
	}
	
	// ========== CRT Tests ==========
	
	@Test
	fun testCrtBasic() {
		// x ≡ 2 (mod 3), x ≡ 3 (mod 5), x ≡ 2 (mod 7)
		// Solution: x ≡ 23 (mod 105)
		val result = crt(listOf(2.s to 3.s, 3.s to 5.s, 2.s to 7.s))
		assertEquals(23.s, result)
	}
	
	@Test
	fun testCrtSimple() {
		// x ≡ 1 (mod 2), x ≡ 2 (mod 3)
		// Solution: x ≡ 5 (mod 6)
		val result = crt(listOf(1.s to 2.s, 2.s to 3.s))
		// Result should be 5 or equivalent mod 6
		assertTrue(result % 6.s == 5.s || result == 5.s)
	}
	
	@Test
	fun testCrtSingleConstraint() {
		val result = crt(listOf(3.s to 7.s))
		assertEquals(3.s, result)
	}
	
	@Test
	fun testCrtEBasic() {
		val (result, modulus) = crtE(listOf(2.s to 3.s, 3.s to 5.s))
		assertEquals(15.s, modulus)
		assertEquals(2.s, result % 3.s)
		assertEquals(3.s, result % 5.s)
	}
	
	@Test
	fun testCrtWithMixedTypes() {
		val result1 = crt(listOf(2 to 3, 3 to 5))
		assertTrue(result1 % 3.s == 2.s)
		assertTrue(result1 % 5.s == 3.s)
		
		val result2 = crt(listOf(2.s to 3, 3.s to 5))
		assertTrue(result2 % 3.s == 2.s)
		assertTrue(result2 % 5.s == 3.s)
		
		val result3 = crt(listOf(2 to 3.s, 3 to 5.s))
		assertTrue(result3 % 3.s == 2.s)
		assertTrue(result3 % 5.s == 3.s)
	}
	
	// simplifyCrt was folded into a generalized crt (be526eb); these cover the same cases through crtE
	@Test
	fun testCrtECoprime() {
		assertEquals(8.s to 15.s, crtE(listOf(2.s to 3.s, 3.s to 5.s)))
	}

	@Test
	fun testCrtENoSolution() {
		// 2 mod 4 means even, but 3 mod 6 means odd
		assertFailsWith<IllegalArgumentException> { crtE(listOf(2.s to 4.s, 3.s to 6.s)) }
	}

	@Test
	fun testCrtENonCoprimeModuli() {
		// 1 mod 6 and 1 mod 9 combine to 1 mod lcm(6, 9) = 18
		assertEquals(1.s to 18.s, crtE(listOf(1.s to 6.s, 1.s to 9.s)))
		assertEquals(10.s to 12.s, crtE(listOf(2.s to 4.s, 4.s to 6.s)))
	}

	// ========== Root Tests ==========
	
	@Test
	fun testRootFloorPerfectSquares() {
		assertEquals(1.s, 1.s.rootFloor())
		assertEquals(2.s, 4.s.rootFloor())
		assertEquals(3.s, 9.s.rootFloor())
		assertEquals(4.s, 16.s.rootFloor())
		assertEquals(5.s, 25.s.rootFloor())
		assertEquals(10.s, 100.s.rootFloor())
	}
	
	@Test
	fun testRootFloorNonPerfectSquares() {
		assertEquals(1.s, 2.s.rootFloor())
		assertEquals(1.s, 3.s.rootFloor())
		assertEquals(2.s, 5.s.rootFloor())
		assertEquals(3.s, 10.s.rootFloor())
		assertEquals(9.s, 99.s.rootFloor())
		assertEquals(10.s, 101.s.rootFloor())
	}
	
	@Test
	fun testRootFloorZero() {
		assertEquals(0.s, 0.s.rootFloor())
	}
	
	@Test
	fun testRootFloorLarge() {
		assertEquals(100.s, 10000.s.rootFloor())
		assertEquals(316.s, 100000.s.rootFloor())
	}
	
	@Test
	fun testRootCeilPerfectSquares() {
		assertEquals(1.s, 1.s.rootCeil())
		assertEquals(2.s, 4.s.rootCeil())
		assertEquals(3.s, 9.s.rootCeil())
		assertEquals(4.s, 16.s.rootCeil())
		assertEquals(5.s, 25.s.rootCeil())
		assertEquals(10.s, 100.s.rootCeil())
	}
	
	@Test
	fun testRootCeilNonPerfectSquares() {
		assertEquals(2.s, 2.s.rootCeil())
		assertEquals(2.s, 3.s.rootCeil())
		assertEquals(3.s, 5.s.rootCeil())
		assertEquals(4.s, 10.s.rootCeil())
		assertEquals(10.s, 99.s.rootCeil())
		assertEquals(11.s, 101.s.rootCeil())
	}
	
	@Test
	fun testRootCeilZero() {
		assertEquals(0.s, 0.s.rootCeil())
	}
	
	@Test
	fun testRootCeilLarge() {
		assertEquals(100.s, 10000.s.rootCeil())
		assertEquals(317.s, 100000.s.rootCeil())
	}
	
	@Test
	fun testRootFloorNegativeThrows() {
		assertFailsWith<IllegalArgumentException> {
			(-1).s.rootFloor()
		}
	}
	
	@Test
	fun testRootCeilNegativeThrows() {
		assertFailsWith<IllegalArgumentException> {
			(-1).s.rootCeil()
		}
	}
	
	@Test
	fun testRootFloorAndCeilConsistency() {
		// For perfect squares, floor and ceil should be equal
		for (i in 0..20) {
			val square = (i * i).s
			assertEquals(i.s, square.rootFloor())
			assertEquals(i.s, square.rootCeil())
		}
		
		// For non-perfect squares, ceil should be floor + 1
		for (i in 1..20) {
			val nonSquare = (i * i + 1).s
			val floor = nonSquare.rootFloor()
			val ceil = nonSquare.rootCeil()
			assertEquals(floor + 1.s, ceil)
		}
	}
	
	// ========== Integration Tests ==========
	
	@Test
	fun testGcdLcmRelationship() {
		// For any two numbers a and b: a * b = gcd(a,b) * lcm(a,b)
		val a = 12.s
		val b = 18.s
		val g = gcd(a, b)
		val l = lcm(a, b)
		assertEquals(a * b, g * l)
	}
	
	@Test
	fun testEgcdVerification() {
		// Test multiple cases to verify egcd correctness
		val testCases = listOf(
			10.s to 15.s,
			7.s to 13.s,
			48.s to 180.s,
			100.s to 35.s
		)
		
		for ((a, b) in testCases) {
			val (g, x, y) = egcd(a, b)
			assertEquals(gcd(a, b), g)
			assertEquals(g, a * x + b * y)
		}
	}
	
	@Test
	fun testCrtVerification() {
		val constraints = listOf(2.s to 3.s, 3.s to 5.s, 2.s to 7.s)
		val result = crt(constraints)
		
		// Verify all constraints are satisfied
		for ((remainder, modulus) in constraints) {
			assertEquals(remainder, result % modulus)
		}
	}
	
	@Test
	fun testPrimeFactorsToAllDivisors() {
		// Verify that allDivisors matches what we'd get from primeFactors
		val n = 60
		val factors = n.primeFactors()
		val divisors = n.allDivisors()
		
		// Count should be product of (exponent + 1) for each prime
		val expectedCount = factors.map { it.second + 1 }.fold(1) { acc, i -> acc * i }
		assertEquals(expectedCount, divisors.size)
		
		// All divisors should divide n
		assertTrue(divisors.all { n divBy it })
	}
	
	@Test
	fun testRootSquareRoundTrip() {
		// Test that (root * root) ≈ original
		for (i in 0..100) {
			val n = i.s
			val root = n.rootFloor()
			assertTrue(root * root <= n)
			assertTrue((root + 1.s) * (root + 1.s) > n || (root + 1.s) * (root + 1.s) == n)
		}
	}
	
	@Test
	fun testDivByWithGcd() {
		// If gcd(a,b) = d, then a divBy d and b divBy d
		val pairs = listOf(10.s to 15.s, 48.s to 180.s, 7.s to 13.s)
		
		for ((a, b) in pairs) {
			val d = gcd(a, b)
			assertTrue(a divBy d)
			assertTrue(b divBy d)
		}
	}
}
