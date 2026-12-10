@file:Suppress("WrapUnaryOperator")

package me.kroppeb.aoc.helpers.sint

import kotlin.test.*

class SintCollectionsTest {
	
	@Test
	fun testElementAt() {
		val list = listOf(10.s, 20.s, 30.s, 40.s)
		assertEquals(10.s, list.elementAt(0.s))
		assertEquals(30.s, list.elementAt(2.s))
		assertEquals(40.s, list.elementAt(3.s))
	}
	
	@Test
	fun testElementAtOutOfBounds() {
		val list = listOf(10.s, 20.s, 30.s)
		assertFailsWith<IndexOutOfBoundsException> {
			list.elementAt(5.s)
		}
	}
	
	@Test
	fun testElementAtOrElse() {
		val list = listOf(10.s, 20.s, 30.s)
		assertEquals(20.s, list.elementAtOrElse(1.s) { -1.s })
		assertEquals(-1.s, list.elementAtOrElse(10.s) { -1.s })
		assertEquals(-1.s, list.elementAtOrElse(-1.s) { -1.s })
	}
	
	@Test
	fun testElementAtOrNull() {
		val list = listOf(10.s, 20.s, 30.s)
		assertEquals(20.s, list.elementAtOrNull(1.s))
		assertNull(list.elementAtOrNull(10.s))
		assertNull(list.elementAtOrNull(-1.s))
	}
	
	@Test
	fun testGetOrNull() {
		val list = listOf(10.s, 20.s, 30.s)
		assertEquals(20.s, list.getOrNull(1.s))
		assertNull(list.getOrNull(10.s))
		assertNull(list.getOrNull(-1.s))
	}
	
	@Test
	fun testGetOrElse() {
		val list = listOf(10.s, 20.s, 30.s)
		assertEquals(20.s, list.getOrElse(1.s) { -1.s })
		assertEquals(-1.s, list.getOrElse(10.s) { -1.s })
		assertEquals(-99.s, list.getOrElse(-1.s) { -99.s })
	}
	
	@Test
	fun testIdxOf() {
		val list = listOf(10.s, 20.s, 30.s, 20.s)
		assertEquals(1.s, list.idxOf(20.s))
		assertEquals(0.s, list.idxOf(10.s))
		assertEquals(-1.s, list.idxOf(99.s))
	}
	
	@Test
	fun testIdxOfFirst() {
		val list = listOf(10.s, 20.s, 30.s, 40.s)
		assertEquals(1.s, list.idxOfFirst { it > 15.s })
		assertEquals(2.s, list.idxOfFirst { it > 25.s })
		assertEquals(-1.s, list.idxOfFirst { it > 50.s })
	}
	
	@Test
	fun testIdxOfLast() {
		val list = listOf(10.s, 20.s, 30.s, 40.s)
		assertEquals(3.s, list.idxOfLast { it > 15.s })
		assertEquals(1.s, list.idxOfLast { it < 25.s })
		assertEquals(-1.s, list.idxOfLast { it > 50.s })
	}
	
	@Test
	fun testLastIdxOf() {
		val list = listOf(10.s, 20.s, 30.s, 20.s)
		assertEquals(3.s, list.lastIdxOf(20.s))
		assertEquals(0.s, list.lastIdxOf(10.s))
		assertEquals(-1.s, list.lastIdxOf(99.s))
	}
	
	@Test
	fun testDrop() {
		val list = listOf(1.s, 2.s, 3.s, 4.s, 5.s)
		assertEquals(listOf(3.s, 4.s, 5.s), list.drop(2.s))
		assertEquals(listOf(5.s), list.drop(4.s))
		assertEquals(emptyList(), list.drop(10.s))
		assertEquals(list, list.drop(0.s))
	}
	
	@Test
	fun testDropString() {
		val str = "hello"
		assertEquals("llo", str.drop(2.s))
		assertEquals("", str.drop(10.s))
		assertEquals(str, str.drop(0.s))
	}
	
	@Test
	fun testDropLast() {
		val list = listOf(1.s, 2.s, 3.s, 4.s, 5.s)
		assertEquals(listOf(1.s, 2.s, 3.s), list.dropLast(2.s))
		assertEquals(listOf(1.s), list.dropLast(4.s))
		assertEquals(emptyList(), list.dropLast(10.s))
		assertEquals(list, list.dropLast(0.s))
	}
	
	@Test
	fun testDropLastString() {
		val str = "hello"
		assertEquals("hel", str.dropLast(2.s))
		assertEquals("", str.dropLast(10.s))
		assertEquals(str, str.dropLast(0.s))
	}
	
	@Test
	fun testFilterIdx() {
		val list = listOf(10.s, 20.s, 30.s, 40.s)
		val result = list.filterIdx { idx, value -> idx % 2.s == 0.s }
		assertEquals(listOf(10.s, 30.s), result)
	}
	
	@Test
	fun testFilterIdxWithValue() {
		val list = listOf(10.s, 20.s, 30.s, 40.s)
		val result = list.filterIdx { idx, value -> value > 15.s && idx < 3.s }
		assertEquals(listOf(20.s, 30.s), result)
	}
	
	@Test
	fun testSliceWithRange() {
		val list = listOf(10.s, 20.s, 30.s, 40.s, 50.s)
		assertEquals(listOf(20.s, 30.s, 40.s), list.slice(1.s..3.s))
		assertEquals(listOf(10.s), list.slice(0.s..0.s))
		assertEquals(emptyList(), list.slice(3.s..2.s))
	}
	
	@Test
	fun testSliceWithIndices() {
		val list = listOf(10.s, 20.s, 30.s, 40.s, 50.s)
		assertEquals(listOf(10.s, 30.s, 50.s), list.slice(listOf(0.s, 2.s, 4.s)))
		assertEquals(listOf(30.s, 30.s), list.slice(listOf(2.s, 2.s)))
	}
	
	@Test
	fun testTake() {
		val list = listOf(1.s, 2.s, 3.s, 4.s, 5.s)
		assertEquals(listOf(1.s, 2.s, 3.s), list.take(3.s))
		assertEquals(listOf(1.s), list.take(1.s))
		assertEquals(list, list.take(10.s))
		assertEquals(emptyList(), list.take(0.s))
	}
	
	@Test
	fun testTakeString() {
		val str = "hello"
		assertEquals("hel", str.take(3.s))
		assertEquals("", str.take(0.s))
		assertEquals(str, str.take(10.s))
	}
	
	@Test
	fun testTakeLast() {
		val list = listOf(1.s, 2.s, 3.s, 4.s, 5.s)
		assertEquals(listOf(3.s, 4.s, 5.s), list.takeLast(3.s))
		assertEquals(listOf(5.s), list.takeLast(1.s))
		assertEquals(list, list.takeLast(10.s))
		assertEquals(emptyList(), list.takeLast(0.s))
	}
	
	@Test
	fun testTakeLastString() {
		val str = "hello"
		assertEquals("llo", str.takeLast(3.s))
		assertEquals("", str.takeLast(0.s))
		assertEquals(str, str.takeLast(10.s))
	}
	
	@Test
	fun testFlatMapIdx() {
		val list = listOf(1.s, 2.s, 3.s)
		val result = list.flatMapIdx { idx, value -> listOf(idx, value) }
		assertEquals(listOf(0.s, 1.s, 1.s, 2.s, 2.s, 3.s), result)
	}
	
	@Test
	fun testMapIdx() {
		val list = listOf(10.s, 20.s, 30.s)
		val result = list.mapIdx { idx, value -> idx + value }
		assertEquals(listOf(10.s, 21.s, 32.s), result)
	}
	
	@Test
	fun testMapIdxNotNull() {
		val list = listOf(10.s, 20.s, 30.s)
		val result = list.mapIdxNotNull { idx, value -> 
			if (value > 15.s) idx else null 
		}
		assertEquals(listOf(1.s, 2.s), result)
	}
	
	@Test
	fun testWithIdx() {
		val list = listOf("a", "b", "c")
		val indexed = list.withIdx().toList()
		assertEquals(3, indexed.size)
		assertEquals(IdxValue(0.s, "a"), indexed[0])
		assertEquals(IdxValue(1.s, "b"), indexed[1])
		assertEquals(IdxValue(2.s, "c"), indexed[2])
	}
	
	@Test
	fun testCnt() {
		val list = listOf(1.s, 2.s, 3.s, 4.s, 5.s)
		assertEquals(5.s, list.cnt())
		
		val empty = emptyList<Sint>()
		assertEquals(0.s, empty.cnt())
	}
	
	@Test
	fun testCntWithPredicate() {
		val list = listOf(1.s, 2.s, 3.s, 4.s, 5.s)
		assertEquals(3.s, list.cnt { it > 2.s })
		assertEquals(2.s, list.cnt { it % 2.s == 0.s })
		assertEquals(0.s, list.cnt { it > 10.s })
	}
	
	@Test
	fun testFoldIdx() {
		val list = listOf(2.s, 6.s, -1.s, 15.s)
		val result = list.foldIdx("O") { idx, acc, value -> "$acc:$idx=$value" }
		assertEquals("O:0=2:1=6:2=-1:3=15", result)
	}
	
	@Test
	fun testFoldRightIdx() {
		val list = listOf(2.s, 6.s, -1.s, 15.s)
		val result = list.foldRightIdx("O") { idx, value, acc -> "$acc:$idx=$value" }
		assertEquals("O:3=15:2=-1:1=6:0=2", result)
	}
	
	@Test
	fun testForEachIdx() {
		val list = listOf(10.s, 20.s, 30.s)
		val indices = mutableListOf<Sint>()
		val values = mutableListOf<Sint>()
		list.forEachIdx { idx, value ->
			indices.add(idx)
			values.add(value)
		}
		assertEquals(listOf(0.s, 1.s, 2.s), indices)
		assertEquals(list, values)
	}
	
	@Test
	fun testOnEachIdx() {
		val list = listOf(10.s, 20.s, 30.s)
		val indices = mutableListOf<Pair<Sint, Sint>>()
		val result = list.onEachIdx { idx, value -> indices.add(idx to value) }
		assertEquals(list, result) // onEach returns the original collection
		assertEquals(listOf(0.s to 10.s, 1.s to 20.s, 2.s to 30.s), indices)
	}
	
	@Test
	fun testReduceIdx() {
		val list = listOf(2.s, 6.s, -1.s, 15.s)
		val result = list.reduceIdx { idx, acc, value -> idx + value * acc}
		// 1+6*2=13, 2-1*13=-11, 3+15*-11=-162
		assertEquals(-162.s, result)
	}
	
	@Test
	fun testReduceIdxEmpty() {
		val empty = emptyList<Sint>()
		assertFailsWith<UnsupportedOperationException> {
			empty.reduceIdx { idx, acc, value -> idx + value * acc }
		}
	}
	
	@Test
	fun testReduceIdxOrNull() {
		val list = listOf(2.s, 6.s, -1.s, 15.s)
		val result = list.reduceIdxOrNull { idx, acc, value -> idx + value * acc }
		assertEquals(-162.s, result)
		
		val empty = emptyList<Sint>()
		assertNull(empty.reduceIdxOrNull { idx, acc, value -> idx + value * acc })
	}
	
	@Test
	fun testReduceRightIdx() {
		val list = listOf(2.s, 6.s, -1.s, 15.s)
		val result = list.reduceRightIdx { idx, value, acc -> idx + value * acc }
		// 2-1*15=-13, 1+6*-13=-77, 0+2*-77=-154
		assertEquals(-154.s, result)
	}

	@Test
	fun testReduceRightIdxEmpty() {
		val empty = emptyList<Sint>()
		assertFailsWith<UnsupportedOperationException> {
			empty.reduceRightIdx { idx, acc, value -> idx + value * acc }
		}
	}
	
	@Test
	fun testReduceRightIdxOrNull() {
		val list = listOf(2.s, 6.s, -1.s, 15.s)
		val result = list.reduceRightIdxOrNull { idx, value, acc -> idx + value * acc }
		assertEquals(-154.s, result)
		
		val empty = emptyList<Sint>()
		assertNull(empty.reduceRightIdxOrNull { idx, value, acc -> acc + value })
	}
	
	@Test
	fun testRunningFoldIdx() {
		val list = listOf(2.s, 6.s, -1.s, 15.s)
		val result = list.runningFoldIdx("O") { idx, acc, value -> "$acc:$idx=$value" }
		assertEquals(listOf("O", "O:0=2", "O:0=2:1=6", "O:0=2:1=6:2=-1", "O:0=2:1=6:2=-1:3=15"), result)
	}
	
	@Test
	fun testRunningReduceIdx() {
		val list = listOf(2.s, 6.s, -1.s, 15.s)
		val result = list.runningReduceIdx { idx, acc, value -> idx + value * acc }
		assertEquals(listOf(2.s, 13.s, -11.s, -162.s), result)
	}
	
	@Test
	fun testScanIdx() {
		val list = listOf(2.s, 6.s, -1.s, 15.s)
		val result = list.scanIdx("O") { idx, acc, value -> "$acc:$idx=$value" }
		assertEquals(listOf("O", "O:0=2", "O:0=2:1=6", "O:0=2:1=6:2=-1", "O:0=2:1=6:2=-1:3=15"), result)
	}
	
	@Test
	fun testChunked() {
		val list = listOf(1.s, 2.s, 3.s, 4.s, 5.s, 6.s, 7.s)
		val chunked = list.chunked(3.s)
		assertEquals(3, chunked.size)
		assertEquals(listOf(1.s, 2.s, 3.s), chunked[0])
		assertEquals(listOf(4.s, 5.s, 6.s), chunked[1])
		assertEquals(listOf(7.s), chunked[2])
	}
	
	@Test
	fun testChunkedWithTransform() {
		val list = listOf(1.s, 2.s, 3.s, 4.s, 5.s)
		val result = list.chunked(2.s) { it.sum() }
		assertEquals(listOf(3.s, 7.s, 5.s), result)
	}
	
	@Test
	fun testWindowed() {
		val list = listOf(1.s, 2.s, 3.s, 4.s, 5.s)
		val windowed = list.windowed(3.s)
		assertEquals(3, windowed.size)
		assertEquals(listOf(1.s, 2.s, 3.s), windowed[0])
		assertEquals(listOf(2.s, 3.s, 4.s), windowed[1])
		assertEquals(listOf(3.s, 4.s, 5.s), windowed[2])
	}
	
	@Test
	fun testWindowedWithStep() {
		val list = listOf(1.s, 2.s, 3.s, 4.s, 5.s, 6.s)
		val windowed = list.windowed(2.s, 2.s)
		assertEquals(3, windowed.size)
		assertEquals(listOf(1.s, 2.s), windowed[0])
		assertEquals(listOf(3.s, 4.s), windowed[1])
		assertEquals(listOf(5.s, 6.s), windowed[2])
	}
	
	@Test
	fun testWindowedPartial() {
		val list = listOf(1.s, 2.s, 3.s, 4.s, 5.s)
		val windowed = list.windowed(3.s, 2.s, partialWindows = true)
		assertEquals(3, windowed.size)
		assertEquals(listOf(1.s, 2.s, 3.s), windowed[0])
		assertEquals(listOf(3.s, 4.s, 5.s), windowed[1])
		assertEquals(listOf(5.s), windowed[2])
	}
	
	@Test
	fun testWindowedWithTransform() {
		val list = listOf(1.s, 2.s, 3.s, 4.s, 5.s)
		val result = list.windowed(3.s, transform = { it.sum() })
		assertEquals(listOf(6.s, 9.s, 12.s), result)
	}
	
	@Test
	fun testAverageOfSint() {
		val list = listOf(1.s, 2.s, 3.s, 4.s, 5.s)
		assertEquals(3.0, list.average())
		
		val empty = emptyList<Sint>()
		assertTrue(empty.average().isNaN())
	}
	
	@Test
	fun testListGetWithSintRange() {
		val list = listOf(10.s, 20.s, 30.s, 40.s, 50.s)
		val sublist = list[1.s..3.s]
		assertEquals(listOf(20.s, 30.s, 40.s), sublist)
	}
	
	@Test
	fun testListGetWithSintProgression() {
		val list = listOf(10.s, 20.s, 30.s, 40.s, 50.s, 60.s)
		val sublist = list[(0.s..4.s) step 2.s]
		assertEquals(listOf(10.s, 30.s, 50.s), sublist)
	}
}
