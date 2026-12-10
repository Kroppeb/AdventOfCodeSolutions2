import me.kroppeb.aoc.helpers.*
import me.kroppeb.aoc.helpers.point.*
import me.kroppeb.aoc.helpers.sint.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class Z3Test {
	@Test
	fun `2024 d13 claw machine`() {
		val a = 94 toP 34
		val b = 22 toP 67
		val prize = 8400 toP 5400
		val cost = z3 {
			val na = int("a")
			val nb = int("b")
			constraint(na ge 0, nb ge 0, a * na + b * nb eq prize)
			minimize(na * 3 + nb)
			solve { (na * 3 + nb).value }
		}
		assertEquals(280.s, cost)
		// the second machine of the example has no solution
		assertNull(z3 {
			val na = int("a")
			val nb = int("b")
			constraint(na ge 0, nb ge 0, (26 toP 66) * na + (67 toP 21) * nb eq (12748 toP 12176))
			solve { na.value }
		})
	}

	@Test
	fun `2025 d10 fewest presses`() {
		val buttons = listOf(listOf(3), listOf(1, 3), listOf(2), listOf(2, 3), listOf(0, 2), listOf(0, 1))
		val target = listOf(3, 5, 4, 7)
		val presses = z3 {
			val n = ints(buttons.size, "n")
			constraint(n.map { it ge 0 })
			for ((i, t) in target.withIndex())
				constraint(sum(buttons.indices.filter { i in buttons[it] }.map { n[it] }) eq t)
			minimize(n.sum())
			solve { n.sum().value }
		}
		assertEquals(10.s, presses)
	}

	@Test
	fun `2023 d24 rock throw, several return values`() {
		val hail = listOf(
			(19 toP 13 toP 30) to (-2 toP 1 toP -2),
			(18 toP 19 toP 22) to (-1 toP -1 toP -2),
			(20 toP 25 toP 34) to (-2 toP -2 toP -4),
		)
		val (p, v) = z3 {
			val p = point3D("P")
			val v = point3D("V")
			for ((i, h) in hail.withIndex()) {
				val t = int("t$i")
				constraint(t ge 0, p + v * t eq h.first + t * h.second)
			}
			solve { p.value to v.value }
		}!!
		assertEquals(24 toP 13 toP 10, p)
		assertEquals(-3 toP 1 toP 2, v)
	}

	@Test
	fun `reals, fractions and mixing`() {
		z3 {
			val m = realPoint("M")
			val x = int("x")
			constraint(m * 2 eq (1 toP 4) + (2 toP 7), x eq 3)
			solve {
				assertFailsWith<IllegalArgumentException> { m.value }
				assertEquals(3.s to 2.s, m.x.fraction)
				assertEquals(5.5, m.y.double)
				assertEquals(11.s to 3.s, (m.y * 2 / x).fraction) // whole x is converted, so this is real division
			}
		}
	}

	@Test
	fun `solveAll and logic`() {
		val sols = z3 {
			val a = int("a")
			val b = int("b")
			constraint(a inRange 0..3, b inRange 0..3, a + b eq 3, (a eq 1).implies(b ne 2) and !(a eq 0))
			solveAll(a, b) { a.value.i to b.value.i }
		}
		assertEquals(setOf(2 to 1, 3 to 0), sols.toSet())
	}
}
