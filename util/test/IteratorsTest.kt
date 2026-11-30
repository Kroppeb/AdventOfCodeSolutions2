import iterators.RepeatingIterator
import iterators.repeatingListIterator
import itertools.padRight
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import me.kroppeb.aoc.helpers.blockBy
import me.kroppeb.aoc.helpers.coroutines.pipeTo
import me.kroppeb.aoc.helpers.frac
import me.kroppeb.aoc.helpers.intersectLazy
import me.kroppeb.aoc.helpers.size
import kotlin.test.Test
import kotlin.test.assertEquals

class IteratorsTest {
	@Test
	fun `blockBy groups runs`() {
		assertEquals(listOf(listOf(1, 1), listOf(2), listOf(1)), listOf(1, 1, 2, 1).blockBy { it })
	}

	@Test
	fun `intersectLazy intersects`() {
		assertEquals(setOf(2), listOf(setOf(1, 2), setOf(2, 3)).intersectLazy())
		assertEquals(setOf(2), listOf<Collection<Int>>(listOf(1, 2), listOf(2, 3)).intersectLazy().toSet())
	}

	@Test
	fun `repeating list iterator`() {
		val it = listOf('a', 'b', 'c').repeatingListIterator()
		assertEquals(listOf('a', 'b', 'c', 'a'), List(4) { _ -> it.next() })
		assertEquals('a', it.previous())
	}

	@Test
	fun `repeating iterator wraps without hasNext`() {
		val it = RepeatingIterator(listOf(1, 2))
		assertEquals(listOf(1, 2, 1), List(3) { _ -> it.next() })
	}

	@Test
	fun `padRight on an iterable is lazy`() {
		assertEquals(listOf(1, 0, 0), listOf(1).padRight(0).take(3).toList())
	}

	@Test
	fun `frac with a negative step`() {
		assertEquals(listOf(listOf(10, 9, 8), listOf(7, 6, 5)), (10 downTo 5).frac(2).map { it.toList() })
	}

	@Test
	fun `frac with a non-unit step`() {
		assertEquals(listOf(listOf(0, 2, 4), listOf(6, 8)), (0..8 step 2).frac(2).map { it.toList() })
	}

	@Test
	fun `size of empty ranges`() {
		assertEquals(0, (5..1).size)
		assertEquals(0, (5 downTo 9).size)
	}

	@Test
	fun `pipeTo closes the overflow channel`() = runBlocking {
		val from = Channel<Int>(Channel.UNLIMITED)
		from.send(1)
		from.close()
		val to = Channel<Int>(Channel.UNLIMITED)
		withTimeout(1000) { assertEquals(emptyList(), (from pipeTo to).toList()) }
	}
}
