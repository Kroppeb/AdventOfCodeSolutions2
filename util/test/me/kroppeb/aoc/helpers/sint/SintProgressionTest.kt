package me.kroppeb.aoc.helpers.sint

import me.kroppeb.aoc.helpers.size
import kotlin.test.*

class SintProgressionTest {
	
	@Test
	fun testProgressionCreation() {
		val progression = SintProgression.fromClosedRange(1.s, 10.s, 2.s)
		assertEquals(1.s, progression.first)
		assertEquals(9.s, progression.last)
		assertEquals(2.s, progression.step)
	}
	
	@Test
	fun testProgressionWithNegativeStep() {
		val progression = SintProgression.fromClosedRange(10.s, 1.s, -2.s)
		assertEquals(10.s, progression.first)
		assertEquals(2.s, progression.last)
		assertEquals(-2.s, progression.step)
	}
	
	@Test
	fun testProgressionZeroStepThrows() {
		assertFailsWith<IllegalArgumentException> {
			SintProgression.fromClosedRange(1.s, 10.s, 0.s)
		}
	}
	
	@Test
	fun testProgressionStep() {
		val progression = (1.s..10.s) step 2.s
		assertEquals(1.s, progression.first)
		assertEquals(9.s, progression.last)
		assertEquals(2.s, progression.step)
	}
	
	@Test
	fun testProgressionStepWithInt() {
		val progression = (1.s..10.s) step 2
		assertEquals(2.s, progression.step)
	}
	
	@Test
	fun testProgressionStepWithLong() {
		val progression = (1.s..10.s) step 2L
		assertEquals(2.s, progression.step)
	}
	
	@Test
	fun testProgressionStepNegative() {
		assertFailsWith<IllegalArgumentException> {
			(1.s..10.s) step -2.s
		}
	}
	
	@Test
	fun testProgressionStepZero() {
		assertFailsWith<IllegalArgumentException> {
			(1.s..10.s) step 0.s
		}
	}
	
	@Test
	fun testProgressionIteration() {
		val progression = (1.s..10.s) step 2.s
		val list = progression.toList()
		assertEquals(listOf(1.s, 3.s, 5.s, 7.s, 9.s), list)
	}
	
	@Test
	fun testProgressionIterationWithStep3() {
		val progression = (0.s..10.s) step 3.s
		val list = progression.toList()
		assertEquals(listOf(0.s, 3.s, 6.s, 9.s), list)
	}
	
	@Test
	fun testProgressionDownTo() {
		val progression = 10.s downTo 1.s
		val list = progression.toList()
		assertEquals(listOf(10.s, 9.s, 8.s, 7.s, 6.s, 5.s, 4.s, 3.s, 2.s, 1.s), list)
	}
	
	@Test
	fun testProgressionDownToWithStep() {
		val progression = (10.s downTo 1.s) step 2.s
		val list = progression.toList()
		assertEquals(listOf(10.s, 8.s, 6.s, 4.s, 2.s), list)
	}
	
	@Test
	fun testProgressionIsEmpty() {
		val empty = SintProgression.fromClosedRange(10.s, 1.s, 2.s)
		assertTrue(empty.isEmpty())
		
		val notEmpty = SintProgression.fromClosedRange(1.s, 10.s, 2.s)
		assertFalse(notEmpty.isEmpty())
		
		val emptyDownward = SintProgression.fromClosedRange(1.s, 10.s, -2.s)
		assertTrue(emptyDownward.isEmpty())
		
		val notEmptyDownward = SintProgression.fromClosedRange(10.s, 1.s, -2.s)
		assertFalse(notEmptyDownward.isEmpty())
	}
	
	@Test
	fun testProgressionSizeS() {
		val progression = (1.s..10.s) step 2.s
		assertEquals(5.s, progression.sizeS)
		
		val progression2 = (0.s..10.s) step 3.s
		assertEquals(4.s, progression2.sizeS)
		
		val downward = (10.s downTo 1.s) step 2.s
		assertEquals(5.s, downward.sizeS)
		
		val empty = SintProgression.fromClosedRange(10.s, 1.s, 2.s)
		assertEquals(0.s, empty.sizeS)
	}
	
	@Test
	fun testProgressionSizeB() {
		val progression = (1.s..10.s) step 2.s
		assertEquals(5.toBigInteger(), progression.sizeB)
	}
	
	@Test
	fun testProgressionContains() {
		val progression = (1.s..10.s) step 2.s
		assertTrue(1.s in progression)
		assertTrue(3.s in progression)
		assertTrue(9.s in progression)
		assertFalse(2.s in progression)
		assertFalse(0.s in progression)
		assertFalse(11.s in progression)
	}
	
	@Test
	fun testProgressionContainsDownward() {
		val progression = (10.s downTo 1.s) step 2.s
		assertTrue(10.s in progression)
		assertTrue(8.s in progression)
		assertTrue(2.s in progression)
		assertFalse(9.s in progression)
		assertFalse(1.s in progression)
	}
	
	@Test
	fun testProgressionContainsAll() {
		val progression = (1.s..10.s) step 2.s
		assertTrue(progression.containsAll(listOf(1.s, 5.s, 9.s)))
		assertFalse(progression.containsAll(listOf(1.s, 2.s, 5.s)))
	}
	
	@Test
	fun testProgressionEquals() {
		val prog1 = (1.s..10.s) step 2.s
		val prog2 = (1.s..10.s) step 2.s
		val prog3 = (1.s..10.s) step 3.s
		
		assertEquals(prog1, prog2)
		assertNotEquals(prog1, prog3)
		
		// Empty progressions are equal
		val empty1 = SintProgression.fromClosedRange(10.s, 1.s, 2.s)
		val empty2 = SintProgression.fromClosedRange(20.s, 5.s, 3.s)
		assertEquals(empty1, empty2)
	}
	
	@Test
	fun testProgressionHashCode() {
		val prog1 = (1.s..10.s) step 2.s
		val prog2 = (1.s..10.s) step 2.s
		assertEquals(prog1.hashCode(), prog2.hashCode())
	}
	
	@Test
	fun testProgressionToString() {
		val prog = (1.s..10.s) step 2.s
		assertEquals("1..9 step 2", prog.toString())
		
		val downward = (10.s downTo 1.s) step 2.s
		assertEquals("10 downTo 2 step 2", downward.toString())
	}
	
	@Test
	fun testProgressionSingleElement() {
		val progression = (5.s..5.s)
		assertEquals(listOf(5.s), progression.toList())
		assertEquals(1.s, progression.sizeS)
	}
	
	@Test
	fun testProgressionExactEndpoint() {
		val progression = (0.s..10.s) step 5.s
		val list = progression.toList()
		assertEquals(listOf(0.s, 5.s, 10.s), list)
	}
	
	@Test
	fun testProgressionNonExactEndpoint() {
		val progression = (0.s..11.s) step 5.s
		val list = progression.toList()
		assertEquals(listOf(0.s, 5.s, 10.s), list)
	}
	
	@Test
	fun testProgressionIterator() {
		val progression = (1.s..5.s)
		val iterator = progression.iterator()
		
		assertTrue(iterator.hasNext())
		assertEquals(1.s, iterator.nextSint())
		
		assertTrue(iterator.hasNext())
		assertEquals(2.s, iterator.nextSint())
		
		assertTrue(iterator.hasNext())
		assertEquals(3.s, iterator.nextSint())
		
		assertTrue(iterator.hasNext())
		assertEquals(4.s, iterator.nextSint())
		
		assertTrue(iterator.hasNext())
		assertEquals(5.s, iterator.nextSint())
		
		assertFalse(iterator.hasNext())
	}
	
	@Test
	fun testProgressionIteratorThrows() {
		val progression = (1.s..1.s)
		val iterator = progression.iterator()
		iterator.nextSint()
		assertFalse(iterator.hasNext())
		assertFailsWith<NoSuchElementException> {
			iterator.nextSint()
		}
	}
	
	@Test
	fun testProgressionWithLargeStep() {
		val progression = (1.s..100.s) step 50.s
		val list = progression.toList()
		// 1, 51 (next would be 101 which is > 100)
		assertEquals(listOf(1.s, 51.s), list)
	}
	
	@Test
	fun testProgressionDownwardNegativeRange() {
		val progression = (-10).s downTo (-20).s
		val list = progression.toList()
		assertEquals(11, list.size)
		assertEquals(-10.s, list.first())
		assertEquals(-20.s, list.last())
	}
	
	@Test
	fun testProgressionCount() {
		val progression = (1.s..10.s) step 2.s
		assertEquals(5, progression.count { true })
		assertEquals(5, progression.count())
	}
	
	@Test
	fun testProgressionFilter() {
		val progression = (1.s..10.s)
		val filtered = progression.filter { it > 5.s }
		assertEquals(listOf(6.s, 7.s, 8.s, 9.s, 10.s), filtered)
	}
	
	@Test
	fun testProgressionMap() {
		val progression = (1.s..5.s)
		val mapped = progression.map { it * 2.s }
		assertEquals(listOf(2.s, 4.s, 6.s, 8.s, 10.s), mapped)
	}
}
