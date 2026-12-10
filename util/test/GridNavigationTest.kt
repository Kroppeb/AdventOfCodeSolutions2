import me.kroppeb.aoc.helpers.Clock
import me.kroppeb.aoc.helpers.grid.*
import me.kroppeb.aoc.helpers.join
import me.kroppeb.aoc.helpers.point.*
import me.kroppeb.aoc.helpers.sint.s
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import kotlin.test.*

internal fun captureStdout(block: () -> Unit): String {
	val old = System.out
	val buf = ByteArrayOutputStream()
	System.setOut(PrintStream(buf, true))
	try {
		block()
	} finally {
		System.setOut(old)
	}
	return buf.toString().replace("\r\n", "\n")
}

private val allClocks = listOf(3 to 6, 3 to 12, 6 to 3, 6 to 9, 9 to 6, 9 to 12, 12 to 3, 12 to 9)

/** Template orientation: `Clock(6, 3)`, x = row going down, y = column going right. */
class ClockTemplateTest {
	@BeforeTest
	fun clock() = Clock(6, 3)

	@Test
	fun `template clock directions`() {
		assertEquals(-1 toP 0, Clock.up)
		assertEquals(1 toP 0, Clock.down)
		assertEquals(0 toP 1, Clock.right)
		assertEquals(0 toP -1, Clock.left)
	}

	@Test
	fun `point shortcuts follow the clock`() {
		val p = 5 toP 5
		assertEquals(4 toP 5, p.up)
		assertEquals(5 toP 6, p.right)
		assertEquals(6 toP 5, p.down)
		assertEquals(5 toP 4, p.left)
		assertEquals(4 toP 6, p.ne)
		assertEquals(6 toP 4, p.sw)
		assertEquals(0 toP 5, p.north(5))
		assertEquals(5 toP 8, p.right(3))
	}

	@Test
	fun `direction chars`() {
		for (c in "^NU") assertEquals(Clock.up, c.toPoint(), "$c")
		for (c in ">ER") assertEquals(Clock.right, c.toPoint(), "$c")
		for (c in "vSD") assertEquals(Clock.down, c.toPoint(), "$c")
		for (c in "<WL") assertEquals(Clock.left, c.toPoint(), "$c")
		assertEquals(Clock.up, 'u'.toPoint())
		assertEquals(Clock.right, 'r'.toPoint())
	}

	@Test
	fun `unknown direction char throws`() {
		assertFailsWith<IllegalStateException> { 'X'.toPoint() }
	}

	@Test
	fun `point plus char`() {
		assertEquals(2 toP 4, (2 toP 3) + 'R')
		assertEquals(1 toP 3, (2 toP 3) + '^')
		assertEquals(3 toP 3, (2 toP 3) - '^')
	}

	@Test
	fun `rotateClock turns clockwise`() {
		assertEquals(Clock.right, Clock.up.rotateClock())
		assertEquals(Clock.down, Clock.right.rotateClock())
		assertEquals(Clock.left, Clock.down.rotateClock())
		assertEquals(Clock.up, Clock.left.rotateClock())
		assertEquals(Clock.left, Clock.up.rotateAntiClock())
	}

	@Test
	fun `rotateClock four times is the identity`() {
		val p = 2 toP -7
		assertEquals(p, p.rotateClock().rotateClock().rotateClock().rotateClock())
		assertEquals(p.manDist(), p.rotateClock().manDist())
		assertEquals(-p, p.rotateClock().rotateClock())
	}

	@Test
	fun `rotateClock works under every clock`() {
		try {
			for ((a, b) in allClocks) {
				Clock(a, b)
				assertEquals(Clock.right, Clock.up.rotateClock(), "$a,$b")
				assertEquals(Clock.down, Clock.right.rotateClock(), "$a,$b")
			}
		} finally {
			Clock(6, 3)
		}
	}

	@Test
	fun `sign abs dot cross`() {
		assertEquals(1 toP -1, (5 toP -3).sign())
		assertEquals(0 toP 0, Point.ZERO.sign())
		assertEquals(5 toP 3, (5 toP -3).abs())
		assertEquals(11.s, (1 toP 2).dot(3 toP 4))
		assertEquals((-2).s, (1 toP 2).cross(3 toP 4))
		assertEquals(8.s, (5 toP -3).manDist())
		assertEquals(5.s, (5 toP -3).chebyshevDist())
		assertEquals(25.s, (3 toP 4).sqrDist())
	}

	@Test
	fun `point arithmetic`() {
		assertEquals(3 toP 6, (1 toP 2) * 3)
		assertEquals(3 toP 6, 3 * (1 toP 2))
		assertEquals(4 toP 6, (1 toP 2) + (3 toP 4))
		assertEquals(-1 toP -2, -(1 toP 2))
	}

	@Test
	fun `relative position checks follow the clock`() {
		assertTrue((0 toP 5).isAbove(1 toP 0))
		assertTrue((0 toP 5).isRightOf(9 toP 4))
		assertTrue((3 toP 5).sameUpDown(3 toP 0))
		assertTrue(Clock.right.isHorizontal())
		assertTrue(Clock.up.isVertical())
	}

	@Test
	fun `quad neighbours are up right down left`() {
		val p = 1 toP 1
		assertEquals(listOf(0 toP 1, 1 toP 2, 2 toP 1, 1 toP 0), p.getQuadNeighbours())
		assertEquals(8, p.getOctNeighbours().toSet().size)
		assertFalse(p in p.getOctNeighbours())
	}

	@Test
	fun `DIRS are the four unit directions`() {
		// Only checks the set: the order/orientation of DIRS depends on which Clock first touched Point.ZERO (see below)
		assertEquals(4, Point.DIRS.toSet().size)
		assertTrue(Point.DIRS.all { it.manDist() == 1.s })
	}

	@Ignore("suspected bug: Point.right/up/... are `by lazy` per instance, so Point.ZERO (and thus Point.DIRS) keeps the directions of the first Clock it was used with")
	@Test
	fun `DIRS updates when the clock changes`() {
		try {
			Clock(6, 3)
			val template = Point.DIRS
			Clock(3, 12)
			val math = Point.DIRS
			// up/right differ between these clocks, so DIRS must differ too
			assertNotEquals(template, math)
			assertEquals(listOf(Clock.up, Clock.right, Clock.down, Clock.left), math)
		} finally {
			Clock(6, 3)
		}
	}

	@Test
	fun `NS_WE sorts in reading order`() {
		val pts = listOf(1 toP 0, 0 toP 1, 0 toP 0)
		assertEquals(listOf(0 toP 0, 0 toP 1, 1 toP 0), pts.sortedWith(PointOrdering.NS_WE))
	}

	@Test
	fun `NS_EW sorts each row east to west`() {
		val pts = listOf(1 toP 0, 0 toP 1, 0 toP 0)
		assertEquals(listOf(0 toP 1, 0 toP 0, 1 toP 0), pts.sortedWith(PointOrdering.NS_EW))
	}
}

class GridBuildingTest {
	@BeforeTest
	fun clock() = Clock(6, 3)

	private val inp = listOf("abcd", "efgh")

	@Test
	fun `grid indexes row then column`() {
		val g = inp.grid()
		assertEquals('a', g[0 toP 0])
		assertEquals('d', g[0 toP 3])
		assertEquals('e', g[1 toP 0])
		assertEquals('h', g[1 toP 3])
	}

	@Test
	fun `grid bounds`() {
		val b = inp.grid().bounds
		assertEquals((0 toP 0) toB (1 toP 3), b)
		assertEquals(2.s, b.xSize)
		assertEquals(4.s, b.ySize)
		assertEquals(8.s, b.area)
		assertTrue(1 toP 3 in b)
		assertFalse(2 toP 0 in b)
		assertFalse(0 toP -1 in b)
	}

	@Test
	fun `grid drops a single trailing empty line`() {
		assertEquals(inp.grid(), (inp + "").grid())
	}

	@Test
	fun `ragged grid throws`() {
		assertFailsWith<IllegalStateException> { listOf("abc", "de", "fgh").grid() }
		assertFailsWith<IllegalStateException> { listOf("abc", "de").grid() }
	}

	@Test
	fun `empty grid throws`() {
		assertFailsWith<IllegalStateException> { emptyList<String>().grid() }
	}

	@Test
	fun `iteration is in reading order`() {
		assertEquals("abcdefgh", inp.grid().map { it.v }.join())
	}

	@Test
	fun `find a unique cell`() {
		val g = listOf("..", ".S").grid()
		assertEquals(1 toP 1, g.single { it.v == 'S' }.p)
	}

	@Test
	fun `getBp and getBpOrNull`() {
		val g = inp.grid()
		assertEquals('g', g.getBp(1 toP 2).v)
		assertNull(g.getBpOrNull(2 toP 2))
		assertFailsWith<IndexOutOfBoundsException> { g.getBp(-1 toP 0) }
	}

	@Test
	fun `mapGrid keeps the layout`() {
		val g = inp.grid().mapGrid { it.v.uppercaseChar() }
		assertEquals(listOf("ABCD", "EFGH").map { it.toList() }, g.items)
		val walls = listOf("#.", ".#").grid().mapGrid { it.v == '#' }
		assertEquals(listOf(listOf(true, false), listOf(false, true)), walls.items)
	}

	@Test
	fun `mapGrid is the identity for every clock`() {
		try {
			for ((a, b) in allClocks) {
				Clock(a, b)
				val g = inp.grid()
				assertEquals(g, g.mapGrid { it.v }, "$a,$b")
			}
		} finally {
			Clock(6, 3)
		}
	}

	@Test
	fun `bounds rows read the grid in reading order for every clock`() {
		try {
			for ((a, b) in allClocks) {
				Clock(a, b)
				val g = inp.grid()
				assertEquals(inp, g.bounds.rows().map { row -> row.map { g[it] }.join() }, "$a,$b")
				assertEquals(listOf("ae", "bf", "cg", "dh"), g.bounds.columns().map { col -> col.map { g[it] }.join() }, "$a,$b")
			}
		} finally {
			Clock(6, 3)
		}
	}

	@Test
	fun `copyWith leaves the original intact`() {
		val g = inp.grid()
		val g2 = g.copyWith(0 toP 1, 'X')
		assertEquals('b', g[0 toP 1])
		assertEquals('X', g2[0 toP 1])
	}

	@Test
	fun `rows and cols`() {
		val g = inp.grid()
		assertEquals(listOf("abcd".toList(), "efgh".toList()), g.rows())
		assertEquals(listOf("ae", "bf", "cg", "dh").map { it.toList() }, g.cols())
	}

	@Test
	fun `grid print reproduces the input`() {
		val out = captureStdout { inp.grid().print { it.v } }
		assertEquals("abcd\nefgh\n", out)
	}

	@Test
	fun `grid print with string transform`() {
		val out = captureStdout { listOf("ab").grid().print { if (it.v == 'a') "[a]" else "." } }
		assertEquals("[a].\n", out)
	}

	@Test
	fun `grid print reproduces the input for every clock`() {
		try {
			for ((a, b) in allClocks) {
				Clock(a, b)
				val out = captureStdout { inp.grid().print { it.v } }
				assertEquals("abcd\nefgh\n", out, "$a,$b")
			}
		} finally {
			Clock(6, 3)
		}
	}
}

class BoundedGridPointTest {
	@BeforeTest
	fun clock() = Clock(6, 3)

	private val g get() = listOf("abcd", "efgh", "ijkl").grid()

	@Test
	fun `neighbours are null at the edges`() {
		val a = g.getBp(0 toP 0)
		assertNull(a.up)
		assertNull(a.left)
		assertNull(a.upRight)
		assertEquals('b', a.right?.v)
		assertEquals('e', a.down?.v)
		assertEquals('f', a.downRight?.v)

		val l = g.getBp(2 toP 3)
		assertNull(l.down)
		assertNull(l.right)
		assertEquals('h', l.up?.v)
		assertEquals('k', l.left?.v)
		assertEquals('g', l.upLeft?.v)
	}

	@Test
	fun `compass aliases match`() {
		val f = g.getBp(1 toP 1)
		assertEquals(f.up, f.north)
		assertEquals(f.right, f.east)
		assertEquals('c', f.northEast?.v)
		assertEquals('i', f.southWest?.v)
	}

	@Test
	fun `offsetOrNull by point and char`() {
		val a = g.getBp(0 toP 0)
		assertEquals('b', a.offsetOrNull('R')?.v)
		assertEquals('b', a.offsetOrNull('>')?.v)
		assertEquals('e', a.offsetOrNull(Clock.down)?.v)
		assertNull(a.offsetOrNull('U'))
		assertNull(a.offsetOrNull(0 toP 4))
		assertEquals('l', a.offsetOrNull(2 toP 3)?.v)
	}

	@Test
	fun `plus throws outside the grid`() {
		val a = g.getBp(0 toP 0)
		assertEquals('e', (a + 'D').v)
		assertFailsWith<IndexOutOfBoundsException> { a + 'U' }
	}

	@Test
	fun `minus gives the point difference`() {
		assertEquals(2 toP 3, g.getBp(2 toP 3) - g.getBp(0 toP 0))
		assertEquals(5.s, g.getBp(2 toP 3).manDistTo(g.getBp(0 toP 0)))
	}

	@Test
	fun `quad neighbours stay in bounds`() {
		assertEquals(listOf('b', 'e'), g.getBp(0 toP 0).getQuadNeighbours().map { it.v })
		assertEquals(listOf('b', 'g', 'j', 'e'), g.getBp(1 toP 1).getQuadNeighbours().map { it.v })
		assertEquals(3, g.getBp(0 toP 0).getOctNeighbours().size)
		assertEquals(8, g.getBp(1 toP 1).getOctNeighbours().size)
		assertEquals(1, g.getBp(0 toP 0).getDiagonalNeighbours().size)
		assertEquals(listOf('a', 'b', 'e'), g.getBp(0 toP 0).getQuadNeighbourHood().map { it.v }.sorted())
	}

	@Test
	fun `rays exclude the start`() {
		val b = g.getBp(0 toP 1)
		assertEquals("cd", b.easts().map { it.v }.join())
		assertEquals("a", b.wests().map { it.v }.join())
		assertEquals("", b.norths().map { it.v }.join())
		assertEquals("fj", b.souths().map { it.v }.join())
	}

	@Test
	fun `inclusive rays include the start`() {
		val b = g.getBp(0 toP 1)
		assertEquals("bcd", b.eastsInc().map { it.v }.join())
		assertEquals("ba", b.westsInc().map { it.v }.join())
		assertEquals("b", b.northsInc().map { it.v }.join())
		assertEquals("bcd", b.eastsSeq().let { listOf(b) + it }.map { it.v }.join())
	}

	@Test
	fun `rays at the edge are empty`() {
		val d = g.getBp(0 toP 3)
		assertEquals(emptyList(), d.easts())
		assertEquals(listOf(d), d.eastsInc())
	}

	@Test
	fun `diagonal ray`() {
		val a = g.getBp(0 toP 0)
		assertEquals("fk", a.sequence(Clock.down + Clock.right).map { it.v }.join())
		assertEquals("afk", a.sequenceInc(Clock.down + Clock.right).map { it.v }.join())
	}
}

class BoundsTest {
	@BeforeTest
	fun clock() = Clock(6, 3)

	@Test
	fun `bounds of a point list is tight`() {
		val b = listOf(1 toP 5, -2 toP 3, 0 toP 4).bounds()
		assertEquals((-2).s..1.s, b.xs)
		assertEquals(3.s..5.s, b.ys)
	}

	@Test
	fun `bounds of a single point`() {
		val b = listOf(3 toP 4).bounds()
		assertEquals(1.s, b.area)
		assertTrue(3 toP 4 in b)
	}

	@Test
	fun `bounds of no points throws`() {
		assertFailsWith<NoSuchElementException> { emptyList<Point>().bounds() }
	}

	@Test
	fun `toB orders the corners`() {
		assertEquals((0 toP 0) toB (2 toP 3), (2 toP 0) toB (0 toP 3))
		assertEquals((0 toP 0) toB (2 toP 3), (0 toP 0)..(2 toP 3))
	}

	@Test
	fun `rows go top to bottom and left to right`() {
		val b = (0 toP 0) toB (1 toP 2)
		assertEquals(
			listOf(
				listOf(0 toP 0, 0 toP 1, 0 toP 2),
				listOf(1 toP 0, 1 toP 1, 1 toP 2),
			),
			b.rows().map { it.toList() }
		)
	}

	@Test
	fun `columns go left to right and top to bottom`() {
		val b = (0 toP 0) toB (1 toP 2)
		assertEquals(
			listOf(
				listOf(0 toP 0, 1 toP 0),
				listOf(0 toP 1, 1 toP 1),
				listOf(0 toP 2, 1 toP 2),
			),
			b.columns().map { it.toList() }
		)
	}

	@Test
	fun `corners under the template clock`() {
		val b = (0 toP 0) toB (2 toP 3)
		assertEquals(0 toP 0, b.nw)
		assertEquals(0 toP 3, b.ne)
		assertEquals(2 toP 0, b.sw)
		assertEquals(2 toP 3, b.se)
	}

	@Test
	fun `expand and retract`() {
		val b = (0 toP 0) toB (2 toP 2)
		assertEquals((-1 toP -1) toB (3 toP 3), b.expand(1))
		assertEquals((1 toP 1) toB (1 toP 1), b.retract(1))
	}

	@Test
	fun `point mod bounds wraps like a torus`() {
		val b = (0 toP 0) toB (2 toP 2)
		assertEquals(2 toP 2, (5 toP -1) % b)
		assertEquals(0 toP 1, (3 toP 1) mod b)
		val off = (1 toP 1) toB (3 toP 3)
		assertEquals(3 toP 1, (0 toP 4) % off)
	}

	@Test
	fun `bounds rays`() {
		val b = (0 toP 0) toB (2 toP 2)
		assertEquals(listOf(1 toP 2), b.easts(1 toP 1))
		assertEquals(listOf(1 toP 1, 1 toP 2), b.eastsInc(1 toP 1))
		assertEquals(listOf(0 toP 1), b.norths(1 toP 1))
		assertFailsWith<IllegalArgumentException> { b.easts(5 toP 5) }
	}

	@Test
	fun `bounds iteration covers the area`() {
		val b = (0 toP 0) toB (1 toP 2)
		assertEquals(6, b.toList().size)
		assertEquals(b.toList().toSet(), b.toSet())
	}

	@Test
	fun `bounds print draws a point set`() {
		val seen = setOf(0 toP 1, 1 toP 0)
		val out = captureStdout { seen.bounds().print { if (it in seen) '#' else '.' } }
		assertEquals(".#\n#.\n", out)
	}

	@Test
	fun `bounds print with negative coordinates`() {
		val pts = setOf(-1 toP -1, 0 toP 1)
		val out = captureStdout { pts.bounds().print { if (it in pts) "#" else "." } }
		assertEquals("#..\n..#\n", out)
	}
}
