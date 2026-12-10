@file:Suppress("UNCHECKED_CAST", "MemberVisibilityCanBePrivate")

package me.kroppeb.aoc.helpers

import com.microsoft.z3.*
import me.kroppeb.aoc.helpers.point.Point
import me.kroppeb.aoc.helpers.point.Point3D
import me.kroppeb.aoc.helpers.point.toP
import me.kroppeb.aoc.helpers.sint.Sint
import me.kroppeb.aoc.helpers.sint.s

/*
 * A thin z3 wrapper. Declare unknowns, add constraints, then read the answer out in solve { }:
 *
 *   val (x, n) = z3 {
 *       val p = point("P"); val n = int("n")
 *       constraint(n ge 0, p + d * n eq target)
 *       minimize(n)
 *       solve { p.value to n.value }        // null when there is no solution
 *   }!!
 *
 * Numbers are whole by default (int, point). Use real / realPoint when values in between can be fractions;
 * mixing them is fine, whole numbers get converted. Comparisons are infix: eq ne lt le gt ge.
 * The first z3 { } in a run takes ~0.3 s to load the native library.
 */
public inline fun <R> z3(block: Z3.() -> R): R = Context().use { Z3(it).block() }

/** A number expression (whole or real). */
public class Z(public val e: ArithExpr<*>) {
	public val isReal: Boolean get() = e.sort is RealSort
	override fun toString(): String = e.toString()
}

/** A true/false expression. */
public class ZB(public val e: BoolExpr) {
	override fun toString(): String = e.toString()
}

public data class ZPoint(val x: Z, val y: Z)
public data class ZPoint3D(val x: Z, val y: Z, val z: Z)

public class Z3(public val ctx: Context) {
	private val constraints = mutableListOf<BoolExpr>()
	private val objectives = mutableListOf<Pair<Boolean, Z>>() // true = minimize

	// --- unknowns and constants ---
	public fun int(name: String): Z = Z(ctx.mkIntConst(name))
	public fun real(name: String): Z = Z(ctx.mkRealConst(name))
	public fun bool(name: String): ZB = ZB(ctx.mkBoolConst(name))
	public fun ints(n: Int, prefix: String): List<Z> = List(n) { int("$prefix$it") }
	public fun reals(n: Int, prefix: String): List<Z> = List(n) { real("$prefix$it") }
	public fun point(name: String): ZPoint = ZPoint(int("$name.x"), int("$name.y"))
	public fun realPoint(name: String): ZPoint = ZPoint(real("$name.x"), real("$name.y"))
	public fun point3D(name: String): ZPoint3D = ZPoint3D(int("$name.x"), int("$name.y"), int("$name.z"))
	public fun realPoint3D(name: String): ZPoint3D = ZPoint3D(real("$name.x"), real("$name.y"), real("$name.z"))

	public fun num(v: Long): Z = Z(ctx.mkInt(v))
	public fun num(v: Int): Z = num(v.toLong())
	public fun num(v: Sint): Z = num(v.l)
	public fun num(p: Point): ZPoint = ZPoint(num(p.x), num(p.y))
	public fun num(p: Point3D): ZPoint3D = ZPoint3D(num(p.x), num(p.y), num(p.z))
	/** The exact fraction [num]/[den], as a real. */
	public fun frac(num: Long, den: Long): Z = Z(ctx.mkReal(num.toString() + "/" + den.toString()))
	public val Int.lit: Z get() = num(this)
	public val Long.lit: Z get() = num(this)
	public val Sint.lit: Z get() = num(this)
	public val Point.lit: ZPoint get() = num(this)
	public val Point3D.lit: ZPoint3D get() = num(this)

	// --- constraints and objectives ---
	public fun constraint(vararg cs: ZB) {
		for (c in cs) constraints += c.e
	}

	public fun constraint(cs: Iterable<ZB>) {
		for (c in cs) constraints += c.e
	}

	public fun minimize(v: Z) {
		objectives += true to v
	}

	public fun maximize(v: Z) {
		objectives += false to v
	}

	/**
	 * Runs z3 on everything added so far. Returns [read] on the solution, or null if there is none.
	 * You can add more constraints and call it again (e.g. to check that the answer is unique).
	 */
	public fun <R> solve(read: Z3Model.() -> R): R? {
		val (status, model) = if (objectives.isEmpty()) {
			val s = ctx.mkSolver()
			s.add(*constraints.toTypedArray())
			val st = s.check()
			st to (if (st == Status.SATISFIABLE) s.model else null)
		} else {
			val o = ctx.mkOptimize()
			o.Add(*constraints.toTypedArray())
			for ((min, v) in objectives) if (min) o.MkMinimize(v.e as Expr<ArithSort>) else o.MkMaximize(v.e as Expr<ArithSort>)
			val st = o.Check()
			st to (if (st == Status.SATISFIABLE) o.model else null)
		}
		return when (status) {
			Status.SATISFIABLE -> Z3Model(model!!).read()
			Status.UNSATISFIABLE -> null
			else -> error("z3 gave up (status $status)")
		}
	}

	/** Every solution, as read by [read] on the given unknowns; adds "not this one again" after each. Stops after [limit]. */
	public fun <R> solveAll(vararg on: Z, limit: Int = 1000, read: Z3Model.() -> R): List<R> {
		val out = mutableListOf<R>()
		while (out.size < limit) {
			var block: ZB? = null
			out += solve {
				block = or(on.map { it ne it.exact })
				read()
			} ?: break
			constraint(block!!)
		}
		return out
	}

	// --- arithmetic ---
	private fun ArithExpr<*>.toReal(): ArithExpr<*> = if (this is IntExpr) ctx.mkInt2Real(this) else this
	private fun pair(a: Z, b: Z): Pair<ArithExpr<ArithSort>, ArithExpr<ArithSort>> =
		if (a.isReal != b.isReal) (a.e.toReal() as ArithExpr<ArithSort>) to (b.e.toReal() as ArithExpr<ArithSort>)
		else (a.e as ArithExpr<ArithSort>) to (b.e as ArithExpr<ArithSort>)

	public operator fun Z.plus(o: Z): Z = pair(this, o).let { (a, b) -> Z(ctx.mkAdd(a, b)) }
	public operator fun Z.minus(o: Z): Z = pair(this, o).let { (a, b) -> Z(ctx.mkSub(a, b)) }
	public operator fun Z.times(o: Z): Z = pair(this, o).let { (a, b) -> Z(ctx.mkMul(a, b)) }
	/** Real division for reals; for two whole numbers z3's integer division (rounds down for a positive divisor). */
	public operator fun Z.div(o: Z): Z = pair(this, o).let { (a, b) -> Z(ctx.mkDiv(a, b)) }
	public operator fun Z.rem(o: Z): Z = Z(ctx.mkMod(this.e as IntExpr, o.e as IntExpr))
	public operator fun Z.unaryMinus(): Z = Z(ctx.mkUnaryMinus(e as ArithExpr<ArithSort>))

	public operator fun Z.plus(o: Int): Z = this + o.lit
	public operator fun Z.minus(o: Int): Z = this - o.lit
	public operator fun Z.times(o: Int): Z = this * o.lit
	public operator fun Z.div(o: Int): Z = this / o.lit
	public operator fun Z.rem(o: Int): Z = this % o.lit
	public operator fun Z.plus(o: Long): Z = this + o.lit
	public operator fun Z.minus(o: Long): Z = this - o.lit
	public operator fun Z.times(o: Long): Z = this * o.lit
	public operator fun Z.div(o: Long): Z = this / o.lit
	public operator fun Z.rem(o: Long): Z = this % o.lit
	public operator fun Z.plus(o: Sint): Z = this + o.lit
	public operator fun Z.minus(o: Sint): Z = this - o.lit
	public operator fun Z.times(o: Sint): Z = this * o.lit
	public operator fun Z.div(o: Sint): Z = this / o.lit
	public operator fun Z.rem(o: Sint): Z = this % o.lit
	public operator fun Int.plus(o: Z): Z = lit + o
	public operator fun Int.minus(o: Z): Z = lit - o
	public operator fun Int.times(o: Z): Z = lit * o
	public operator fun Long.plus(o: Z): Z = lit + o
	public operator fun Long.minus(o: Z): Z = lit - o
	public operator fun Long.times(o: Z): Z = lit * o
	public operator fun Sint.plus(o: Z): Z = lit + o
	public operator fun Sint.minus(o: Z): Z = lit - o
	public operator fun Sint.times(o: Z): Z = lit * o

	public fun abs(v: Z): Z = ite(v ge 0, v, -v)
	public fun ite(c: ZB, a: Z, b: Z): Z = pair(a, b).let { (x, y) -> Z(ctx.mkITE(c.e, x, y) as ArithExpr<*>) }
	public fun sum(vs: Iterable<Z>): Z = vs.reduceOrNull { a, b -> a + b } ?: 0.lit
	@JvmName("sumExt") public fun Iterable<Z>.sum(): Z = sum(this)
	public fun max(a: Z, b: Z): Z = ite(a ge b, a, b)
	public fun min(a: Z, b: Z): Z = ite(a le b, a, b)
	/** 1 if [c] holds, else 0. Handy for counting: `sum(xs.map { count(it gt 0) })`. */
	public fun count(c: ZB): Z = ite(c, 1.lit, 0.lit)

	// --- comparisons ---
	public infix fun Z.eq(o: Z): ZB = pair(this, o).let { (a, b) -> ZB(ctx.mkEq(a, b)) }
	public infix fun Z.ne(o: Z): ZB = !(this eq o)
	public infix fun Z.lt(o: Z): ZB = pair(this, o).let { (a, b) -> ZB(ctx.mkLt(a, b)) }
	public infix fun Z.le(o: Z): ZB = pair(this, o).let { (a, b) -> ZB(ctx.mkLe(a, b)) }
	public infix fun Z.gt(o: Z): ZB = pair(this, o).let { (a, b) -> ZB(ctx.mkGt(a, b)) }
	public infix fun Z.ge(o: Z): ZB = pair(this, o).let { (a, b) -> ZB(ctx.mkGe(a, b)) }
	public infix fun Z.eq(o: Int): ZB = this eq o.lit
	public infix fun Z.ne(o: Int): ZB = this ne o.lit
	public infix fun Z.lt(o: Int): ZB = this lt o.lit
	public infix fun Z.le(o: Int): ZB = this le o.lit
	public infix fun Z.gt(o: Int): ZB = this gt o.lit
	public infix fun Z.ge(o: Int): ZB = this ge o.lit
	public infix fun Z.eq(o: Long): ZB = this eq o.lit
	public infix fun Z.ne(o: Long): ZB = this ne o.lit
	public infix fun Z.lt(o: Long): ZB = this lt o.lit
	public infix fun Z.le(o: Long): ZB = this le o.lit
	public infix fun Z.gt(o: Long): ZB = this gt o.lit
	public infix fun Z.ge(o: Long): ZB = this ge o.lit
	public infix fun Z.eq(o: Sint): ZB = this eq o.lit
	public infix fun Z.ne(o: Sint): ZB = this ne o.lit
	public infix fun Z.lt(o: Sint): ZB = this lt o.lit
	public infix fun Z.le(o: Sint): ZB = this le o.lit
	public infix fun Z.gt(o: Sint): ZB = this gt o.lit
	public infix fun Z.ge(o: Sint): ZB = this ge o.lit
	/** lo <= this <= hi */
	public infix fun Z.inRange(r: IntRange): ZB = (this ge r.first) and (this le r.last)
	public fun distinct(vs: Iterable<Z>): ZB {
		val l = vs.toList()
		val anyReal = l.any { it.isReal }
		return ZB(ctx.mkDistinct(*l.map { (if (anyReal) it.e.toReal() else it.e) as Expr<ArithSort> }.toTypedArray()))
	}

	// --- logic ---
	public infix fun ZB.and(o: ZB): ZB = ZB(ctx.mkAnd(e, o.e))
	public infix fun ZB.or(o: ZB): ZB = ZB(ctx.mkOr(e, o.e))
	public infix fun ZB.implies(o: ZB): ZB = ZB(ctx.mkImplies(e, o.e))
	public infix fun ZB.xor(o: ZB): ZB = ZB(ctx.mkXor(e, o.e))
	public operator fun ZB.not(): ZB = ZB(ctx.mkNot(e))
	public fun and(cs: Iterable<ZB>): ZB = ZB(ctx.mkAnd(*cs.map { it.e }.toTypedArray()))
	public fun or(cs: Iterable<ZB>): ZB = ZB(ctx.mkOr(*cs.map { it.e }.toTypedArray()))
	public val Boolean.lit: ZB get() = ZB(ctx.mkBool(this))

	// --- points ---
	public operator fun ZPoint.plus(o: ZPoint): ZPoint = ZPoint(x + o.x, y + o.y)
	public operator fun ZPoint.minus(o: ZPoint): ZPoint = ZPoint(x - o.x, y - o.y)
	public operator fun ZPoint.plus(o: Point): ZPoint = this + o.lit
	public operator fun ZPoint.minus(o: Point): ZPoint = this - o.lit
	public operator fun Point.plus(o: ZPoint): ZPoint = lit + o
	public operator fun Point.minus(o: ZPoint): ZPoint = lit - o
	public operator fun ZPoint.times(k: Z): ZPoint = ZPoint(x * k, y * k)
	public operator fun ZPoint.times(k: Int): ZPoint = this * k.lit
	public operator fun ZPoint.times(k: Sint): ZPoint = this * k.lit
	public operator fun Point.times(k: Z): ZPoint = lit * k
	public operator fun Z.times(p: ZPoint): ZPoint = p * this
	public operator fun Z.times(p: Point): ZPoint = p.lit * this
	public operator fun Int.times(p: ZPoint): ZPoint = p * this
	public operator fun ZPoint.div(k: Int): ZPoint = ZPoint(x / k, y / k)
	public operator fun ZPoint.unaryMinus(): ZPoint = ZPoint(-x, -y)
	public infix fun ZPoint.eq(o: ZPoint): ZB = (x eq o.x) and (y eq o.y)
	public infix fun ZPoint.eq(o: Point): ZB = this eq o.lit
	public infix fun ZPoint.ne(o: ZPoint): ZB = !(this eq o)
	public infix fun ZPoint.ne(o: Point): ZB = !(this eq o)
	public fun ZPoint.manDist(): Z = abs(x) + abs(y)

	public operator fun ZPoint3D.plus(o: ZPoint3D): ZPoint3D = ZPoint3D(x + o.x, y + o.y, z + o.z)
	public operator fun ZPoint3D.minus(o: ZPoint3D): ZPoint3D = ZPoint3D(x - o.x, y - o.y, z - o.z)
	public operator fun ZPoint3D.plus(o: Point3D): ZPoint3D = this + o.lit
	public operator fun ZPoint3D.minus(o: Point3D): ZPoint3D = this - o.lit
	public operator fun Point3D.plus(o: ZPoint3D): ZPoint3D = lit + o
	public operator fun Point3D.minus(o: ZPoint3D): ZPoint3D = lit - o
	public operator fun ZPoint3D.times(k: Z): ZPoint3D = ZPoint3D(x * k, y * k, z * k)
	public operator fun ZPoint3D.times(k: Int): ZPoint3D = this * k.lit
	public operator fun ZPoint3D.times(k: Sint): ZPoint3D = this * k.lit
	public operator fun Point3D.times(k: Z): ZPoint3D = lit * k
	public operator fun Z.times(p: ZPoint3D): ZPoint3D = p * this
	public operator fun Z.times(p: Point3D): ZPoint3D = p.lit * this
	public operator fun Int.times(p: ZPoint3D): ZPoint3D = p * this
	public infix fun ZPoint3D.eq(o: ZPoint3D): ZB = (x eq o.x) and (y eq o.y) and (z eq o.z)
	public infix fun ZPoint3D.eq(o: Point3D): ZB = this eq o.lit
	public fun ZPoint3D.manDist(): Z = abs(x) + abs(y) + abs(z)

	/** Read values out of a solution. Works on any expression, not just the unknowns: `(a + b).value`. */
	public inner class Z3Model(public val model: Model) {
		private fun eval(v: Z): Expr<*> = model.eval(v.e, true)

		/** The value as a whole number; fails if it's a fraction (use [double] or [fraction] then). */
		public val Z.value: Sint
			get() = when (val r = eval(this)) {
				is IntNum -> r.int64.s
				is RatNum -> {
					require(r.denominator.int64 == 1L) { "$this = $r is not a whole number; use .double or .fraction" }
					r.numerator.int64.s
				}
				else -> error("can't read $this = $r as a number")
			}

		/** The exact value as numerator to denominator. */
		public val Z.fraction: Pair<Sint, Sint>
			get() = when (val r = eval(this)) {
				is IntNum -> r.int64.s to 1.s
				is RatNum -> r.numerator.int64.s to r.denominator.int64.s
				else -> error("can't read $this = $r as a number")
			}

		public val Z.double: Double get() = fraction.let { (n, d) -> n.l.toDouble() / d.l.toDouble() }
		public val ZB.value: Boolean get() = model.eval(e, true).isTrue
		public val ZPoint.value: Point get() = x.value toP y.value
		public val ZPoint3D.value: Point3D get() = Point3D(x.value, y.value, z.value)

		/** The value as a constant expression, e.g. to forbid this solution in a later [solve]. */
		public val Z.exact: Z get() = Z(eval(this) as ArithExpr<*>)
	}
}
