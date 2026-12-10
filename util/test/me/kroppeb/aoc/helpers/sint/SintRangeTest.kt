package me.kroppeb.aoc.helpers.sint

import kotlin.test.*

class SintRangeTest {
	
	@Test
	fun testRangeCreation() {
		val range = 1.s..10.s
		assertEquals(1.s, range.start)
		assertEquals(10.s, range.endInclusive)
		assertEquals(1.s, range.first)
		assertEquals(10.s, range.last)
	}
	
	@Test
	fun testRangeCreationWithInt() {
		val range1 = 1.s..10
		assertEquals(1.s, range1.start)
		assertEquals(10.s, range1.endInclusive)
		
		val range2 = 1..10.s
		assertEquals(1.s, range2.start)
		assertEquals(10.s, range2.endInclusive)
	}
	
	@Test
	fun testRangeCreationWithLong() {
		val range1 = 1.s..10L
		assertEquals(1.s, range1.start)
		assertEquals(10.s, range1.endInclusive)
		
		val range2 = 1L..10.s
		assertEquals(1.s, range2.start)
		assertEquals(10.s, range2.endInclusive)
	}
	
	@Test
	fun testRangeUntil() {
		val range = 1.s..<10.s
		assertEquals(1.s, range.first)
		assertEquals(9.s, range.last)
	}
	
	@Test
	fun testRangeUntilWithInt() {
		val range1 = 1.s..<10
		assertEquals(9.s, range1.last)
		
		val range2 = 1..<10.s
		assertEquals(9.s, range2.last)
	}
	
	@Test
	fun testRangeUntilInfix() {
		val range = 1.s until 10.s
		assertEquals(1.s, range.first)
		assertEquals(9.s, range.last)
	}
	
	@Test
	fun testDownTo() {
		val progression = 10.s downTo 1.s
		assertEquals(10.s, progression.first)
		assertEquals(1.s, progression.last)
		assertEquals(-1.s, progression.step)
	}
	
	@Test
	fun testDownToWithInt() {
		val prog1 = 10.s downTo 1
		assertEquals(10.s, prog1.first)
		assertEquals(1.s, prog1.last)
		
		val prog2 = 10 downTo 1.s
		assertEquals(10.s, prog2.first)
		assertEquals(1.s, prog2.last)
	}
	
	@Test
	fun testRangeContains() {
		val range = 1.s..10.s
		assertTrue(5.s in range)
		assertTrue(1.s in range)
		assertTrue(10.s in range)
		assertFalse(0.s in range)
		assertFalse(11.s in range)
	}
	
	@Test
	fun testRangeIsEmpty() {
		val empty = 5.s..3.s
		assertTrue(empty.isEmpty())
		
		val notEmpty = 3.s..5.s
		assertFalse(notEmpty.isEmpty())
		
		val single = 5.s..5.s
		assertFalse(single.isEmpty())
	}
	
	@Test
	fun testRangeSizeS() {
		val range = 1.s..10.s
		assertEquals(10.s, range.sizeS)
		
		val single = 5.s..5.s
		assertEquals(1.s, single.sizeS)
		
		val empty = 5.s..3.s
		assertEquals(0.s, empty.sizeS)
	}
	
	@Test
	fun testRangeIteration() {
		val range = 1.s..5.s
		val list = mutableListOf<Sint>()
		for (i in range) {
			list.add(i)
		}
		assertEquals(listOf(1.s, 2.s, 3.s, 4.s, 5.s), list)
	}
	
	@Test
	fun testRangeIterationEmpty() {
		val range = 5.s..3.s
		val list = mutableListOf<Sint>()
		for (i in range) {
			list.add(i)
		}
		assertTrue(list.isEmpty())
	}
	
	@Test
	fun testRangeEndExclusive() {
		val range = 1.s..10.s
		assertEquals(11.s, range.endExclusive)
	}
	
	@Test
	fun testRangeEquality() {
		val range1 = 1.s..10.s
		val range2 = 1.s..10.s
		val range3 = 1.s..9.s
		
		assertEquals(range1, range2)
		assertNotEquals(range1, range3)
		
		// Empty ranges are equal
		assertEquals(5.s..3.s, 10.s..8.s)
	}
	
	@Test
	fun testRangeHashCode() {
		val range1 = 1.s..10.s
		val range2 = 1.s..10.s
		assertEquals(range1.hashCode(), range2.hashCode())
		
		// Empty ranges have same hashCode
		assertEquals((5.s..3.s).hashCode(), (10.s..8.s).hashCode())
	}
	
	@Test
	fun testRangeToString() {
		val range = 1.s..10.s
		assertEquals("1..10", range.toString())
	}
	
	@Test
	fun testRangeConstants() {
		assertTrue(SintRange.EMPTY.isEmpty())
		assertFalse(SintRange.MEGA.isEmpty())
		assertFalse(SintRange.INFINITE.isEmpty())
		
		assertEquals(Sint.NEG_MEGA, SintRange.MEGA.first)
		assertEquals(Sint.POS_MEGA, SintRange.MEGA.last)
		
		assertEquals(Sint.MIN_VALUE, SintRange.INFINITE.first)
		assertEquals(Sint.MAX_VALUE, SintRange.INFINITE.last)
	}
	
	@Test
	fun testRangeToList() {
		val range = 1.s..5.s
		val list = range.toList()
		assertEquals(listOf(1.s, 2.s, 3.s, 4.s, 5.s), list)
	}
	
	@Test
	fun testRangeFirst() {
		val range = 3.s..8.s
		assertEquals(3.s, range.first())
	}
	
	@Test
	fun testRangeLast() {
		val range = 3.s..8.s
		assertEquals(8.s, range.last())
	}
	
	@Test
	fun testRangeSizeB() {
		val range = 1.s..10.s
		assertEquals(10.toBigInteger(), range.sizeB)
		
		val empty = 5.s..3.s
		assertEquals(0.toBigInteger(), empty.sizeB)
	}
	
	@Test
	fun testRangeContainsAll() {
		val range = 1.s..10.s
		assertTrue(range.containsAll(listOf(2.s, 5.s, 8.s)))
		assertFalse(range.containsAll(listOf(2.s, 5.s, 11.s)))
	}
}
