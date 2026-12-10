package me.kroppeb.aoc.helpers

import me.kroppeb.aoc.helpers.sint.*
import kotlin.test.*

class UtilTest {
	
	// ========== Binary Search Tests ==========
	
	@Test
	fun testBsLastIBasic() {
		// Find last element where x <= 10
		val result = bsLastI(0, 20) { it <= 10 }
		assertEquals(10, result)
	}
	
	@Test
	fun testBsLastIWithNegative() {
		// Find last element where x <= 0
		val result = bsLastI(-10, 10) { it <= 0 }
		assertEquals(0, result)
	}
	
	@Test
	fun testBsLastIAutoLowerBound() {
		// Without lower bound, should find it automatically
		assertEquals(50, bsLastI(upper = 100) { it <= 50 })
		assertEquals(-50, bsLastI(upper = 100) { it <= -50 })
	}
	
	@Test
	fun testBsFirstIBasic() {
		// Find first element where x >= 10
		val result = bsFirstI(0, 20) { it >= 10 }
		assertEquals(10, result)
	}
	
	@Test
	fun testBsFirstIWithNegative() {
		// Find first element where x >= 0
		val result = bsFirstI(-10, 10) { it >= 0 }
		assertEquals(0, result)
	}
	
	@Test
	fun testBsFirstIAutoUpperBound() {
		// Without upper bound, should find it automatically
		assertEquals(50, bsFirstI(lower = 0) { it >= 50 })
		assertEquals(50, bsFirstI(lower = -500) { it >= 50 })
		assertEquals(-50, bsFirstI(lower = -500) { it >= -50 })
	}
	
	@Test
	fun testBsLastLBasic() {
		// Find last element where x <= 100L
		val result = bsLastL(0L, 200L) { it <= 100L }
		assertEquals(100L, result)
	}
	
	@Test
	fun testBsFirstLBasic() {
		// Find first element where x >= 100L
		val result = bsFirstL(0L, 200L) { it >= 100L }
		assertEquals(100L, result)
	}
	
	@Test
	fun testBsLastSintBasic() {
		// Find last element where x <= 100.s
		val result = bsLast(0.s, 200.s) { it <= 100.s }
		assertEquals(100.s, result)
	}
	
	@Test
	fun testBsFirstSintBasic() {
		// Find first element where x >= 100.s
		val result = bsFirst(0.s, 200.s) { it >= 100.s }
		assertEquals(100.s, result)
	}
	
	@Test
	fun testBsLastWithPredicate() {
		// Find last perfect square <= 160
		val result = bsLast { x ->
			x * x <= 160
		}
		assertEquals(result, 12.s)
	}
	
	@Test
	fun testBsFirstWithPredicate() {
		// Find first number >= 10 whose square is more than 999
		val result = bsFirst(10.s) { it * it >= 999.s }
		assertEquals(32.s, result)
	}
	
	@Test
	fun testListBsLast() {
		val list = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)
		val result = list.bsLast { it <= 5 }
		assertEquals(5, result)
	}
	
	@Test
	fun testListBsFirst() {
		val list = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)
		val result = list.bsFirst { it >= 5 }
		assertEquals(5, result)
	}
	
	@Test
	fun testBsFirstSintAtZero() {
		val result = bsFirst(0.s, 10.s) { it * it >= 0.s }
		assertEquals(0.s, result)
	}
	
	@Test
	fun testBsFirstSintSquareRoots() {
		assertEquals(10.s, bsFirst(0.s, 20.s) { it * it >= 100.s })
		assertEquals(11.s, bsFirst(0.s, 20.s) { it * it >= 101.s })
		assertEquals(1.s, bsFirst(0.s, 10.s) { it * it >= 1.s })
	}
	
	@Test
	fun testBsLastSintSquareRoots() {
		assertEquals(10.s, bsLast(0.s, 20.s) { it * it <= 100.s })
		assertEquals(9.s, bsLast(0.s, 20.s) { it * it <= 99.s })
		// true only at 0, so not monotonic: an explicit lower bound where it fails has no answer
		assertFails { bsLast(-10.s, 10.s) { it * it <= 0.s } }
		assertEquals(0.s, bsLast(0.s, 10.s) { it * it <= 0.s })
	}
	
	@Test
	fun testBsFirstEdgeCaseLowerBoundSatisfies() {
		assertEquals(5.s, bsFirst(5.s, 10.s) { it >= 5.s })
		assertEquals(0.s, bsFirst(0.s, 10.s) { it >= 0.s })
		assertEquals((-5).s, bsFirst((-5).s, 0.s) { it >= -5.s })
	}
	
	@Test
	fun testBsLastEdgeCaseUpperBoundSatisfies() {
		assertEquals(10.s, bsLast(0.s, 10.s) { it <= 10.s })
		assertEquals(0.s, bsLast(-10.s, 0.s) { it <= 0.s })
		assertEquals((-5).s, bsLast(-10.s, (-5).s) { it <= -5.s })
	}
	
	@Test
	fun testBsFirstSingleElementRange() {
		assertEquals(5.s, bsFirst(5.s, 6.s) { it >= 5.s })
		assertEquals(6.s, bsFirst(5.s, 6.s) { it >= 6.s })
	}
	
	@Test
	fun testBsLastSingleElementRange() {
		assertEquals(5.s, bsLast(4.s, 5.s) { it <= 5.s })
		assertEquals(4.s, bsLast(4.s, 5.s) { it <= 4.s })
	}
	
	@Test
	fun testBsFirstAllSatisfy() {
		// the first value that satisfies is the lower bound itself (see BinarySearchTest)
		assertEquals(0.s, bsFirst(0.s, 10.s) { true })
		assertEquals(10.s, bsLast(0.s, 10.s) { true })
	}
	
	@Test
	fun testBsLastNoneSatisfy() {
		assertFails { bsLast(0.s, 10.s) { false } }
		assertFails { bsFirst(0.s, 10.s) { false } }
		assertFails { bsLastI(0, 10) { false } }
		assertFails { bsLastL(0L, 10L) { false } }
	}
	
	@Test
	fun testBsFirstUpperBoundExactly() {
		assertEquals(10.s, bsFirst(0.s, 10.s) { it >= 10.s })
	}
	
	@Test
	fun testBsLastLowerBoundExactly() {
		assertEquals(0.s, bsLast(0.s, 10.s) { it <= 0.s })
	}
	
	@Test
	fun testBsFirstIntEdgeCases() {
		assertEquals(0, bsFirstI(0, 10) { it >= 0 })
		assertEquals(10, bsFirstI(0, 10) { it >= 10 })
		assertEquals(5, bsFirstI(5, 10) { it >= 5 })
	}
	
	@Test
	fun testBsLastIntEdgeCases() {
		assertEquals(10, bsLastI(0, 10) { it <= 10 })
		assertEquals(0, bsLastI(0, 10) { it <= 0 })
		assertEquals(5, bsLastI(0, 5) { it <= 5 })
	}
	
	@Test
	fun testBsFirstLongEdgeCases() {
		assertEquals(0L, bsFirstL(0L, 10L) { it >= 0L })
		assertEquals(10L, bsFirstL(0L, 10L) { it >= 10L })
		assertEquals(5L, bsFirstL(5L, 10L) { it >= 5L })
	}
	
	@Test
	fun testBsLastLongEdgeCases() {
		assertEquals(10L, bsLastL(0L, 10L) { it <= 10L })
		assertEquals(0L, bsLastL(0L, 10L) { it <= 0L })
		assertEquals(5L, bsLastL(0L, 5L) { it <= 5L })
	}
	
	@Test
	fun testBsFirstWithNegativeBounds() {
		assertEquals((-10).s, bsFirst((-10).s, (-5).s) { it >= -10.s })
		assertEquals((-5).s, bsFirst((-10).s, (-5).s) { it >= -5.s })
		assertEquals((-7).s, bsFirst((-10).s, (-5).s) { it >= -7.s })
	}
	
	@Test
	fun testBsLastWithNegativeBounds() {
		assertEquals((-5).s, bsLast((-10).s, (-5).s) { it <= -5.s })
		assertEquals((-10).s, bsLast((-10).s, (-5).s) { it <= -10.s })
		assertEquals((-7).s, bsLast((-10).s, (-5).s) { it <= -7.s })
	}
	
	@Test
	fun testBsFirstCrossingZero() {
		assertEquals(0.s, bsFirst((-5).s, 5.s) { it >= 0.s })
		assertEquals(1.s, bsFirst((-5).s, 5.s) { it >= 1.s })
		assertEquals((-3).s, bsFirst((-5).s, 5.s) { it >= -3.s })
	}
	
	@Test
	fun testBsLastCrossingZero() {
		assertEquals(0.s, bsLast((-5).s, 5.s) { it <= 0.s })
		assertEquals((-1).s, bsLast((-5).s, 5.s) { it <= -1.s })
		assertEquals(3.s, bsLast((-5).s, 5.s) { it <= 3.s })
	}
	
	@Test
	fun testBsFirstNonMonotonicPredicate() {
		assertEquals(5.s, bsFirst(0.s, 10.s) { it == 5.s || it > 5.s })
	}
	
	@Test
	fun testBsLastNonMonotonicPredicate() {
		assertEquals(5.s, bsLast(0.s, 10.s) { it == 5.s || it < 5.s })
	}
	
	// ========== Mod/Rem Range Tests ==========
	
	@Test
	fun testSintRemSintRange() {
		// 15 % (2..5) should wrap within range
		val result = 15.s % (2.s..5.s)
		assertTrue(result >= 2.s && result <= 5.s)
		// 0:4 , 1:5, 2:2, 3:3, 4:4, 5:5, 6:2, 7:3, 8:4, 9:5
		// 10:2, 11:3, 12:4, 13:5, 14:2, 15:3
		assertEquals(3.s, result)
	}
	
	@Test
	fun testSintRemSintRangeWrapping() {
		// Test that values wrap correctly
		assertEquals(0.s, 0.s % (0.s..3.s))
		assertEquals(1.s, 1.s % (0.s..3.s))
		assertEquals(2.s, 2.s % (0.s..3.s))
		assertEquals(3.s, 3.s % (0.s..3.s))
		assertEquals(0.s, 4.s % (0.s..3.s))
		assertEquals(1.s, 5.s % (0.s..3.s))
	}
	
	@Test
	fun testSintRemIntRange() {
		assertEquals(3.s, 15.s % (2..5))
	}
	
	@Test
	fun testSintRemLongRange() {
		assertEquals(3.s, 15.s % (2L..5L))
	}

	@Test
	fun testIntRemSintRange() {
		assertEquals(3.s, 15 % (2.s..5.s))
	}
	
	@Test
	fun testLongRemSintRange() {
		assertEquals(3.s, 15L % (2.s..5.s))
	}
	
	@Test
	fun testSintModSintRange() {
		// mod is infix version of rem
		val result = 15.s mod (2.s..5.s)
		assertEquals(15.s % (2.s..5.s), result)
	}
	
	@Test
	fun testSintModIntRange() {
		val result = 15.s mod (2..5)
		assertEquals(15.s % (2..5), result)
	}
	
	// ========== Pure State Loop Tests ==========

	private val tailThenCycle = { n: Int -> if (n < 4) n + 1 else 2 } // 0, 1, then 2 3 4 2 3 4 ...

	@Test
	fun testPureStateLoopLongAndSintSteps() {
		// 10^12 doesn't fit in an Int; (10^12 - 2) % 3 == 2, so the cycle 2 3 4 lands on 4
		assertEquals(4, pureStateLoop(0, 1_000_000_000_000L, tailThenCycle))
		assertEquals(4, pureStateLoop(0, 1_000_000_000_000L.s, tailThenCycle))
		assertEquals(0, pureStateLoop(0, 0L, tailThenCycle))
		assertEquals(1, pureStateLoop(0, 1, tailThenCycle))
	}

	@Test
	fun testPureStateLoopCallCounts() {
		var calls = 0
		// back to the start after 3 steps: detected right there, not one step later
		assertEquals(1, pureStateLoop(0, 1_000_000_000) { calls++; (it + 1) % 3 })
		assertEquals(3, calls)
		calls = 0
		// skipSteps is honoured: nothing is remembered before step 10
		assertEquals(1, pureStateLoop(0, 1_000_000_000, 10) { calls++; (it + 1) % 3 })
		assert(calls in 11..14) { "calls=$calls" }
	}

	@Test
	fun testPureStateLoopScoreIntSteps() {
		// the score is a running total that grows by the same amount each cycle (like a tower height): +1 per step here
		var total = 0
		assertEquals(1_000_000_000_000L.s, pureStateLoopScore(0, 1_000_000_000_000L) { total++; ((it + 1) % 3) to total.s })
		total = 0
		assertEquals(7.s, pureStateLoopScore(0, 7) { total++; ((it + 1) % 3) to total.s })
	}
	
	@Test
	fun testPureStateLoopBasic() {
		// Simple counter increment
		val result = pureStateLoop(0, 10) { it + 1 }
		assertEquals(10, result)
	}
	
	@Test
	fun testPureStateLoopWithCycle() {
		// State that cycles: 0 -> 1 -> 2 -> 0 -> 1 -> 2 ...
		val result = pureStateLoop(0, 100) { (it + 1) % 3 }
		assertEquals(1, result) // 100 % 3 = 1
	}
	
	@Test
	fun testPureStateLoopWithSkip() {
		// Skip first 5 steps when detecting cycles
		val result = pureStateLoop(0, 20, 5) { (it + 1) % 3 }
		assertEquals(2, result)
	}
	
	@Test
	fun testPureStateLoopComplexState() {
		// State is a list
		val result = pureStateLoop(listOf(1, 2, 3), 5) { list ->
			list.map { it + 1 }
		}
		assertEquals(listOf(6, 7, 8), result)
	}
	
	@Test
	fun testPureStateLoopDetectsCycle() {
		// Should detect cycle and extrapolate
		val result = pureStateLoop(1, 1000000) { n ->
			when (n) {
				1 -> 2
				2 -> 3
				3 -> 1 // cycles back
				else -> n
			}
		}
		assertEquals(2, result)
	}
//
//	@Test
//	fun testPureStateLoopScoreBasic() {
//		// Each step adds its value to score
//		val result = pureStateLoopScore(1.s, 10.s) { state ->
//			(state + 1.s) to state
//		}
//		// Sum of 1 + 2 + 3 + ... + 10 = 55
//		assertEquals(55.s, result)
//	}
//
//	@Test
//	fun testPureStateLoopScoreWithCycle() {
//		// State cycles, scores accumulate
//		val result = pureStateLoopScore(0.s, 100.s) { state ->
//			val nextState = (state + 1.s) % 3.s
//			nextState to state
//		}
//		// Should detect cycle and extrapolate score
//		assertNotNull(result)
//	}
//
//	@Test
//	fun testPureStateLoopScoreWithSkip() {
//		val result = pureStateLoopScore(1.s, 20.s, 5.s) { state ->
//			(state + 1.s) to state
//		}
//		assertNotNull(result)
//	}
	
	// ========== SortKey Tests ==========
	
	@Test
	fun testSortKeyIntegers() {
		val keys = listOf(3, 1, 4, 1, 5, 9, 2, 6)
		val sorted = keys.sortedBy { SortKey(it) }
		assertEquals(listOf(1, 1, 2, 3, 4, 5, 6, 9), sorted)
	}
	
	@Test
	fun testSortKeyStrings() {
		val keys = listOf("banana", "apple", "cherry")
		val sorted = keys.sortedBy { SortKey(it) }
		assertEquals(listOf("apple", "banana", "cherry"), sorted)
	}
	
	@Test
	fun testSortKeyLists() {
		val keys = listOf(
			listOf(1, 2),
			listOf(1, 1),
			listOf(2, 1),
			listOf(1, 2, 3)
		)
		val sorted = keys.sortedBy { SortKey(it) }
		assertEquals(listOf(
			listOf(1, 1),
			listOf(1, 2),
			listOf(1, 2, 3),
			listOf(2, 1)
		), sorted)
	}
	
	@Test
	fun testSortKeyPairs() {
		val keys = listOf(
			2 to 3,
			1 to 5,
			2 to 1,
			1 to 3
		)
		val sorted = keys.sortedBy { SortKey(it) }
		assertEquals(listOf(
			1 to 3,
			1 to 5,
			2 to 1,
			2 to 3
		), sorted)
	}
	
	@Test
	fun testSortKeyTriples() {
		val keys = listOf(
			Triple(1, 2, 3),
			Triple(1, 2, 2),
			Triple(1, 3, 1),
			Triple(2, 1, 1)
		)
		val sorted = keys.sortedBy { SortKey(it) }
		assertEquals(listOf(
			Triple(1, 2, 2),
			Triple(1, 2, 3),
			Triple(1, 3, 1),
			Triple(2, 1, 1)
		), sorted)
	}
	
	@Test
	fun testSortKeyMixed() {
		// Lists can contain different comparable types at same positions
		val keys = listOf(
			listOf(1, "b"),
			listOf(1, "a"),
			listOf(2, "a")
		)
		val sorted = keys.sortedBy { SortKey(it) }
		assertEquals(listOf(
			listOf(1, "a"),
			listOf(1, "b"),
			listOf(2, "a")
		), sorted)
	}
	
	@Test
	fun testAsSortKey() {
		val key = 42.asSortKey()
		assertEquals(42, key.key)
	}
	
	// ========== Brachylog Operators Tests ==========
	
	@Test
	fun testBehead() {
		// b() = drop(1) = Behead
		val list = listOf(1, 2, 3, 4, 5)
		assertEquals(listOf(2, 3, 4, 5), list.b())
	}
	
	@Test
	fun testBeheadEmpty() {
		// TODO: is this intended?
		assertEquals(emptyList<Int>(), emptyList<Int>().b())
	}
	
	@Test
	fun testBeheadSingleElement() {
		assertEquals(emptyList<Int>(), listOf(1).b())
	}
	
	@Test
	fun testGroup() {
		// g() = listOf(this) = Group
		assertEquals(listOf(42), 42.g())
		assertEquals(listOf("hello"), "hello".g())
	}
	
	@Test
	fun testHead() {
		// h() = first() = Head
		val list = listOf(1, 2, 3, 4, 5)
		assertEquals(1, list.h())
	}
	
	@Test
	fun testHeadThrowsOnEmpty() {
		assertFailsWith<NoSuchElementException> {
			emptyList<Int>().h()
		}
	}
	
	@Test
	fun testKnife() {
		// k() = dropLast(1) = Knife
		val list = listOf(1, 2, 3, 4, 5)
		assertEquals(listOf(1, 2, 3, 4), list.k())
	}
	
	@Test
	fun testKnifeEmpty() {
		// TODO: is this intended?
		assertEquals(emptyList<Int>(), emptyList<Int>().k())
	}
	
	@Test
	fun testKnifeSingleElement() {
		assertEquals(emptyList<Int>(), listOf(1).k())
	}
	
	@Test
	fun testTail() {
		// t() = last() = Tail
		val list = listOf(1, 2, 3, 4, 5)
		assertEquals(5, list.t())
	}
	
	@Test
	fun testTailThrowsOnEmpty() {
		assertFailsWith<NoSuchElementException> {
			emptyList<Int>().t()
		}
	}
	
	@Test
	fun testBrachylogChaining() {
		// Can chain brachylog operators
		val list = listOf(1, 2, 3, 4, 5)
		assertEquals(listOf(2, 3, 4), list.b().k()) // Behead then Knife
		assertEquals(2, list.b().h()) // Behead then Head
		assertEquals(4, list.k().t()) // Knife then Tail
	}
	
	// ========== dropLastWhile Tests ==========
	
	@Test
	fun testDropLastWhileBasic() {
		val list = listOf(1, 2, 3, 4, 5, 6)
		val result = list.dropLastWhile { it > 3 }
		assertEquals(listOf(1, 2, 3), result)
	}
	
	@Test
	fun testDropLastWhileNone() {
		val list = listOf(1, 2, 3, 4, 5)
		val result = list.dropLastWhile { it > 10 }
		assertEquals(listOf(1, 2, 3, 4, 5), result)
	}
	
	@Test
	fun testDropLastWhileAll() {
		val list = listOf(1, 2, 3, 4, 5)
		val result = list.dropLastWhile { it > 0 }
		assertEquals(emptyList(), result)
	}
	
	@Test
	fun testDropLastWhileEmpty() {
		val result = emptyList<Int>().dropLastWhile { it > 0 }
		assertEquals(emptyList(), result)
	}
	
	@Test
	fun testDropLastWhileWithStrings() {
		val list = listOf("a", "b", "c", "d", "e")
		val result = list.dropLastWhile { it >= "c" }
		assertEquals(listOf("a", "b"), result)
	}
	
	@Test
	fun testDropLastWhileSingleElement() {
		assertEquals(emptyList(), listOf(1).dropLastWhile { true })
		assertEquals(listOf(1), listOf(1).dropLastWhile { false })
	}
	
	@Test
	fun testDropLastWhileComplex() {
		// Drop trailing zeros
		val list = listOf(1, 2, 0, 3, 0, 0, 0)
		val result = list.dropLastWhile { it == 0 }
		assertEquals(listOf(1, 2, 0, 3), result)
	}
}
