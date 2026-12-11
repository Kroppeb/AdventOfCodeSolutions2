import me.kroppeb.aoc.helpers.*
import me.kroppeb.aoc.helpers.point.*
import me.kroppeb.aoc.helpers.collections.DefaultMap
import me.kroppeb.aoc.helpers.collections.default
import me.kroppeb.aoc.helpers.collections.defaultMapOf
import me.kroppeb.aoc.helpers.collections.extensions.*
import me.kroppeb.aoc.helpers.sint.*
import kotlin.test.*

class CombinatoricsTest {
	@Test
	fun `pairWise gives unordered pairs`() {
		assertEquals(listOf(1 to 2, 1 to 3, 2 to 3), listOf(1, 2, 3).pairWise())
		assertEquals(listOf(1 to 2, 1 to 3, 2 to 3), sequenceOf(1, 2, 3).asIterable().pairWise())
	}

	@Test
	fun `pairWise of tiny inputs is empty`() {
		assertEquals(emptyList(), emptyList<Int>().pairWise())
		assertEquals(emptyList(), listOf(1).pairWise())
	}

	@Test
	fun `pairWise is index based`() {
		assertEquals(listOf(1 to 1), listOf(1, 1).pairWise())
	}

	@Test
	fun `orderedPairWise gives both orders but no self pairs`() {
		assertEquals(
			listOf(1 to 2, 1 to 3, 2 to 1, 2 to 3, 3 to 1, 3 to 2),
			listOf(1, 2, 3).orderedPairWise()
		)
		assertEquals(listOf(5 to 5, 5 to 5), listOf(5, 5).orderedPairWise())
	}

	@Test
	fun `selfPairWise and cartesianSquare`() {
		assertEquals(listOf(1 to 1, 1 to 2, 2 to 2), listOf(1, 2).selfPairWise())
		assertEquals(listOf(1 to 1, 1 to 2, 2 to 1, 2 to 2), listOf(1, 2).cartesianSquare())
	}

	@Test
	fun `cartesianPower is lexicographic`() {
		assertEquals(
			listOf(listOf('+', '+'), listOf('+', '*'), listOf('*', '+'), listOf('*', '*')),
			listOf('+', '*').cartesianPower(2)
		)
		assertEquals(listOf(listOf('+'), listOf('*')), listOf('+', '*').cartesianPower(1))
		assertEquals(27, listOf(1, 2, 3).cartesianPower(3).size)
	}

	@Test
	fun `cartesianPower of 0 is one empty list`() {
		assertEquals(listOf(emptyList()), listOf('+', '*').cartesianPower(0))
	}

	@Test
	fun `cartesianProduct`() {
		assertEquals(listOf(1 to 'a', 1 to 'b', 2 to 'a', 2 to 'b'), listOf(1, 2).cartesianProduct(listOf('a', 'b')))
		assertEquals(listOf(11, 21, 12, 22).sorted(), listOf(1, 2).cartesianProduct(listOf(10, 20)) { a, b -> a + b }.sorted())
	}

	@Test
	fun `powerSet permutations and subsets`() {
		val ps = listOf(1, 2, 3).powerSet()
		assertEquals(8, ps.size)
		assertTrue(emptyList<Int>() in ps)
		assertEquals(setOf(1, 2, 3), ps.maxBy { it.size }.toSet())
		assertEquals(6, listOf(1, 2, 3).permutations().toSet().size)
		assertEquals(listOf(emptyList<Int>()), emptyList<Int>().permutations())
		assertEquals(listOf(listOf(1, 2), listOf(1, 3), listOf(2, 3)), listOf(1, 2, 3).subSetsWithLength(2))
	}
}

class TopNTest {
	private val words = listOf("a", "ccc", "bb", "dddd")

	@Test
	fun `maxBy and minBy with a count`() {
		assertEquals(listOf("dddd", "ccc"), words.maxBy(2) { it.length })
		assertEquals(listOf("a", "bb"), words.minBy(2) { it.length })
		assertEquals(listOf("dddd", "ccc"), words.maxBy(2.s) { it.length })
	}

	@Test
	fun `top n larger than the list returns everything`() {
		assertEquals(4, words.maxBy(10) { it.length }.size)
		assertEquals(emptyList(), emptyList<Int>().max(3))
	}

	@Test
	fun `max and min with a count`() {
		assertEquals(listOf(5, 4, 2), listOf(5, 1, 4, 2).max(3))
		assertEquals(listOf(1, 2), listOf(5, 1, 4, 2).min(2))
		assertEquals(listOf(5, 4), listOf(5, 1, 4, 2).max(2.s))
	}

	@Test
	fun `maxOf and minOf with a count`() {
		assertEquals(listOf(4, 3), words.maxOf(2) { it.length })
		assertEquals(listOf(1, 2), words.minOf(2) { it.length })
	}

	@Test
	fun `allMaxBy keeps ties`() {
		assertEquals(listOf("ab", "cd"), listOf("ab", "c", "cd").allMaxBy { it.length })
		assertEquals(listOf("c"), listOf("ab", "c", "cd").allMinBy { it.length })
		assertEquals(emptyList(), emptyList<String>().allMaxBy { it.length })
	}

	@Test
	fun `minMax`() {
		assertEquals(-1 to 7, listOf(3, -1, 7).minMax())
	}

	@Test
	fun `allEqual`() {
		assertTrue(emptyList<Int>().allEqual())
		assertTrue(listOf(1).allEqual())
		assertTrue(listOf(2, 2, 2).allEqual())
		assertFalse(listOf(2, 2, 3).allEqual())
		assertTrue(listOf(null, null).allEqual())
	}

	@Test
	fun `countEach and blocks`() {
		assertEquals(mapOf('a' to 2.s, 'b' to 1.s), "aba".toList().countEach())
		assertEquals(listOf(listOf(1, 1), listOf(2), listOf(1)), listOf(1, 1, 2, 1).blocks())
		assertEquals(listOf(1 to 2.s, 2 to 1.s), listOf(1, 1, 2).blockCounts())
	}

	@Test
	fun `ascending checks`() {
		assertTrue(listOf(1, 2, 2, 3).isAscending())
		assertFalse(listOf(1, 2, 2, 3).isStrictAscending())
		assertTrue(listOf(3, 1).isStrictDescending())
		assertTrue(listOf(1, 2, 3).areDistinct())
		assertFalse(listOf(1, 2, 1).areDistinct())
	}
}

class ReshapeTest {
	@Test
	fun `transpose lists`() {
		assertEquals(listOf(listOf(1, 4), listOf(2, 5), listOf(3, 6)), listOf(listOf(1, 2, 3), listOf(4, 5, 6)).transpose())
		assertEquals(emptyList(), emptyList<List<Int>>().transpose())
	}

	@Test
	fun `transpose strings`() {
		assertEquals(listOf("ad", "be", "cf"), listOf("abc", "def").transpose())
	}

	@Test
	fun `transpose twice is the identity`() {
		val g = listOf("abc", "def", "ghi", "jkl")
		assertEquals(g, g.transpose().transpose())
	}

	@Test
	fun `ragged transpose throws, variants do not`() {
		val ragged = listOf(listOf(1, 2), listOf(3))
		assertFailsWith<IllegalArgumentException> { ragged.transpose() }
		assertEquals(listOf(listOf(1, 3)), ragged.transposeOrStop())
		assertEquals(listOf(listOf(1, 3), listOf(2, null)), ragged.transposeOrNulls())
	}

	@Test
	fun `rotateLeft and rotateRight`() {
		val l = listOf(1, 2, 3, 4)
		assertEquals(listOf(2, 3, 4, 1), l.rotateLeft(1))
		assertEquals(listOf(4, 1, 2, 3), l.rotateRight(1))
		assertEquals(l, l.rotateLeft(0))
		assertEquals(l, l.rotateLeft(4))
	}

	@Test
	fun `rotate wraps modulo the size`() {
		val l = listOf(1, 2, 3, 4)
		assertEquals(listOf(2, 3, 4, 1), l.rotateLeft(5))
		assertEquals(listOf(4, 1, 2, 3), l.rotateLeft(-1))
		assertEquals(listOf(3, 4, 1, 2), l.rotateRight(6.s))
		assertEquals(listOf(2, 3, 4, 1), l.rotateLeft(1_000_000_001.s))
	}

	@Test
	fun `rotating an empty list is empty`() {
		assertEquals(emptyList(), emptyList<Int>().rotateLeft(1))
	}

	@Test
	fun `scan helpers`() {
		assertEquals(listOf(1, 3, 6), listOf(1, 2, 3).cumSum())
		assertEquals(listOf(1, 2, 6), listOf(1, 2, 3).scan { a, b -> a * b })
		assertEquals(emptyList(), emptyList<Int>().scan { a, b -> a + b })
		assertEquals(listOf("1", "3", "6"), listOf(1, 2, 3).stateScan(0) { s, x -> (s + x) to "${s + x}" })
	}

	@Test
	fun `splitOn`() {
		assertEquals(listOf(listOf(1), listOf(2, 3)), listOf(1, 0, 2, 3).splitOn { it == 0 })
	}

	@Test
	fun `copyWith on lists and maps`() {
		val l = listOf(1, 2, 3)
		assertEquals(listOf(1, 9, 3), l.copyWith(1, 9))
		assertEquals(listOf(1, 2, 3), l)
		val m = mapOf("a" to 1)
		assertEquals(mapOf("a" to 2), m.copyWith("a") { (it ?: 0) + 1 })
		assertEquals(mapOf("a" to 1, "b" to 1), m.copyWith("b") { (it ?: 0) + 1 })
	}
}

class RangeHelpersTest {
	private fun r(a: Int, b: Int) = a.s..b.s

	@Test
	fun `unions merges overlapping ranges`() {
		assertEquals(listOf(r(1, 5), r(7, 8)), listOf(r(1, 3), r(2, 5), r(7, 8)).unions())
	}

	@Test
	fun `unions merges touching ranges but keeps gaps`() {
		assertEquals(listOf(r(1, 4)), listOf(r(3, 4), r(1, 2)).unions())
		assertEquals(listOf(r(1, 2), r(4, 5)), listOf(r(4, 5), r(1, 2)).unions())
	}

	@Test
	fun `unions absorbs contained ranges and bridges gaps`() {
		assertEquals(listOf(r(1, 10)), listOf(r(1, 10), r(2, 3)).unions())
		assertEquals(listOf(r(1, 10)), listOf(r(2, 3), r(1, 10)).unions())
		assertEquals(listOf(r(1, 12)), listOf(r(10, 12), r(1, 3), r(2, 11)).unions())
		assertEquals(listOf(r(1, 20)), listOf(r(5, 6), r(8, 9), r(11, 12), r(1, 20)).unions())
	}

	@Test
	fun `unions skips empty ranges`() {
		assertEquals(listOf(r(1, 2)), listOf(r(5, 4), r(1, 2)).unions())
		assertEquals(emptyList(), emptyList<SintRange>().unions())
	}

	@Test
	fun `unions with negative ranges`() {
		assertEquals(listOf(r(-10, -1), r(3, 3)), listOf(r(-5, -1), r(3, 3), r(-10, -4)).unions())
	}

	@Test
	fun `range set membership and size`() {
		val set = listOf(r(1, 3), r(2, 5), r(7, 8)).union()
		assertEquals(7.s, set.sizeS)
		assertTrue(4.s in set)
		assertFalse(6.s in set)
		assertFalse(0.s in set)
		assertFalse(9.s in set)
		assertEquals(listOf(1, 2, 3, 4, 5, 7, 8).s, set.toList())
	}

	@Test
	fun `range set union of two sets`() {
		val a = listOf(r(1, 3), r(10, 12)).union()
		val b = listOf(r(2, 5), r(20, 20)).union()
		assertEquals(listOf(r(1, 5), r(10, 12), r(20, 20)), a.union(b).ranges.values.toList())
	}

	@Test
	fun `range set size matches brute force`() {
		val ranges = listOf(r(3, 9), r(1, 2), r(15, 30), r(8, 16), r(40, 41), r(41, 41))
		val brute = ranges.flatMap { it.toList() }.toSet()
		val set = ranges.union()
		assertEquals(brute.size.s, set.sizeS)
		assertEquals(brute.sorted(), set.toList())
	}

	@Test
	fun `tryUnion intersect merge`() {
		assertEquals(r(1, 4), r(1, 2).tryUnion(r(3, 4))) // neighbours merge
		assertNull(r(1, 2).tryUnion(r(4, 5)))
		assertEquals(r(1, 4), r(1, 3).tryUnion(r(3, 4)))
		assertEquals(r(3, 5), r(1, 5).intersect(r(3, 8)))
		assertTrue(r(1, 2).intersect(r(5, 8)).isEmpty())
		assertEquals(r(1, 8), r(1, 2).merge(r(5, 8)))
	}

	@Test
	fun `fracture splits another range around this one`() {
		assertEquals(listOf(r(0, 2), r(3, 5), r(6, 9)), r(3, 5).fracture(r(0, 9)))
		assertEquals(listOf(r(3, 5)), r(0, 9).fracture(r(3, 5)))
		assertEquals(listOf(r(20, 30)), r(0, 9).fracture(r(20, 30)))
	}

	@Test
	fun `minMaxRange`() {
		assertEquals(-1..7, listOf(3, -1, 7).minMaxRange())
		assertEquals(r(-1, 7), listOf(3, -1, 7).s.minMaxRange())
		assertEquals(r(1, 5), listOf("a", "abcde", "ab").minMaxRangeOf { it.length.s })
	}

	@Test
	fun `wrap into a range`() {
		assertEquals(1, 7 % (1..3))
		assertEquals(9, -1 % (0..9))
		assertEquals(3, 0 mod (1..3))
		assertEquals(3.s, 0.s % r(1, 3))
	}
}

class DefaultMapTest {
	@Test
	fun `list default collects values`() {
		val m = mutableMapOf<String, MutableList<Int>>().default()
		m["a"].add(1)
		m["a"].add(2)
		assertEquals(listOf(1, 2), m["a"])
		assertEquals(1, m.size)
	}

	@Test
	fun `get writes the default`() {
		val m = mutableMapOf<String, MutableSet<Int>>().default()
		assertFalse("b" in m)
		m["b"]
		assertTrue("b" in m)
		assertEquals(emptySet(), m["b"])
	}

	@Test
	fun `int and sint counters`() {
		val c = mutableMapOf<Char, Int>().default()
		for (ch in "abca") c[ch] += 1
		assertEquals(2, c['a'])
		assertEquals(0, c['z'])

		val s = mutableMapOf<Char, Sint>().default()
		for (ch in "abca") s[ch] = s[ch] + 1.s
		assertEquals(2.s, s['a'])
	}

	@Test
	fun `custom default value and lambda`() {
		val c = mapOf<String, Int>().default(7)
		assertEquals(7, c["x"])
		val l = mapOf<String, Int>().default { it.length }
		assertEquals(3, l["abc"])
		val d = defaultMapOf<Int, Sint> { (it * 2).s }
		assertEquals(10.s, d[5])
	}

	@Test
	fun `default copies the source map`() {
		val src = mutableMapOf("a" to 1)
		val d = src.default()
		assertEquals(1, d["a"])
		d["b"] += 1
		assertFalse("b" in src)
	}

	@Test
	fun `default lambda may recurse into the map`() {
		lateinit var fib: DefaultMap<Int, Long>
		fib = defaultMapOf { n -> if (n < 2) n.toLong() else fib[n - 1] + fib[n - 2] }
		assertEquals(12586269025L, fib[50])
	}
}

class QueueHelpersTest {
	@Test
	fun `withFIFOList visits in breadth first order`() {
		val order = mutableListOf<Int>()
		withFIFOList(listOf(1)) { s ->
			order += s
			if (s < 4) yieldFrom(listOf(s * 2, s * 2 + 1))
		}
		assertEquals(listOf(1, 2, 3, 4, 5, 6, 7), order)
	}

	@Test
	fun `withLIFOList visits depth first`() {
		val order = mutableListOf<Int>()
		withLIFOList(listOf(1)) { s ->
			order += s
			if (s < 4) yieldAll(s * 2, s * 2 + 1)
		}
		assertEquals(listOf(1, 3, 7, 6, 2, 5, 4), order)
	}

	@Test
	fun `withFIFO with multiple starts and no visited set`() {
		val order = mutableListOf<Int>()
		withFIFOList(listOf(1, 1)) { s ->
			order += s
			if (s < 3) yield(s + 1)
		}
		assertEquals(listOf(1, 1, 2, 2, 3, 3), order)
	}

	@Test
	fun `withFIFO single start and yield returns its value`() {
		val got = mutableListOf<Int>()
		withFIFO(0) { s ->
			if (s < 2) got += yield(s + 10)
		}
		assertEquals(listOf(10), got)
	}

	@Test
	fun `empty start list runs nothing`() {
		var ran = false
		withFIFOList(emptyList<Int>()) { ran = true }
		assertFalse(ran)
	}

	@Test
	fun `drainFirst on a deque`() {
		val q = dequeOf(1, 2)
		val out = mutableListOf<Int>()
		q.drainFirst { out += it; if (it == 1) q.addLast(3) }
		assertEquals(listOf(1, 2, 3), out)
		assertTrue(q.isEmpty())
	}
}

class LazyCombinatoricsTest {
	@Test
	fun `seq versions match the list versions exactly`() {
		for (n in 0..6) {
			val xs = ('a'..'z').take(n)
			assertEquals(xs.permutations(), xs.permutationsSeq().toList(), "permutations $n")
			assertEquals(xs.powerSet(), xs.powerSetSeq().toList(), "powerSet $n")
			for (k in 0..4) {
				assertEquals(xs.cartesianPower(k), xs.cartesianPowerSeq(k).toList(), "cartesianPower $n^$k")
				assertEquals(xs.subSetsWithLength(k), xs.subSetsWithLengthSeq(k).toList(), "subSets $n choose $k")
			}
		}
	}

	@Test
	fun `seq versions stop early on huge inputs`() {
		val big = (1..40).toList()
		assertEquals((1..40).toList(), big.permutationsSeq().first())          // 40! permutations
		assertEquals(listOf(listOf(), listOf(40)), big.powerSetSeq().take(2).toList()) // 2^40 subsets
		assertEquals(List(30) { 1 }, big.cartesianPowerSeq(30).first())         // 40^30 tuples
		assertEquals(listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 21),
			big.subSetsWithLengthSeq(20).drop(1).first())
	}

	@Test
	fun `bounds iterate lazily in the same order`() {
		val b = Bounds(0..2, 0..1)
		assertEquals(listOf(0 toP 0, 0 toP 1, 1 toP 0, 1 toP 1, 2 toP 0, 2 toP 1), b.toList())
		// a 4M x 4M box: building every point first would need ~16e12 points
		val huge = Bounds(0..4_000_000, 0..4_000_000)
		assertEquals(0 toP 5, huge.first { it.y == 5.s })
		assertEquals(listOf(0 toP 0 toP 0, 0 toP 0 toP 1), Bounds3D(0..1, 0..1, 0..1).take(2))
	}
}
