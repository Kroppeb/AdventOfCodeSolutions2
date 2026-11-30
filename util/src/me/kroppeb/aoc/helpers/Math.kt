package me.kroppeb.aoc.helpers


import me.kroppeb.aoc.helpers.sint.*
import java.lang.IllegalArgumentException
import kotlin.math.ceil
import kotlin.math.sqrt


public fun gcd(a: Int, b: Int): Int = gcd(a.s, b.s).i
public fun gcd(a: Long, b: Long): Long = gcd(a.s, b.s).l
public fun gcd(a: Sint, b: Sint): Sint = if (a.isZero()) b.abs() else gcd(b mod a, a)

// g is always non-negative
public fun egcd(a: Int, b: Int): Triple<Int, Int, Int> {
	if (a == 0) return if (b < 0) Triple(-b, 0, -1) else Triple(b, 0, 1)
	val (g, x, y) = egcd(b % a, a)
	return Triple(g, y - (b / a) * x, x)
}

public fun egcd(a: Long, b: Long): Triple<Long, Long, Long> {
	if (a == 0L) return if (b < 0) Triple(-b, 0, -1) else Triple(b, 0, 1)
	val (g, x, y) = egcd(b % a, a)
	return Triple(g, y - (b / a) * x, x)
}

public fun egcd(a: Sint, b: Sint): Triple<Sint, Sint, Sint> {
	if (a.isZero()) return if (b < 0) Triple(-b, 0.s, -1.s) else Triple(b, 0.s, 1.s)
	val (g, x, y) = egcd(b mod a, a)
	return Triple(g, y - (b.floorDiv(a)) * x, x)
}

@JvmName("intGcd")
public fun Iterable<Int>.gcd(): Int = reduce(::gcd)

@JvmName("longGcd")
public fun Iterable<Long>.gcd(): Long = reduce(::gcd)

@JvmName("sintGcd")
public fun Iterable<Sint>.gcd(): Sint = reduce(::gcd)

public fun gcd(vararg e: Int): Int = e.toList().gcd()
public fun gcd(vararg e: Long): Long = e.toList().gcd()

@Suppress("FINAL_UPPER_BOUND")
public fun <TSint : Sint> gcd(vararg e: TSint): Sint = e.toList().gcd()

// floor((a + b) / 2) without overflowing: shared bits plus half of the differing bits
public fun floorAverage(a: Int, b: Int): Int = (a and b) + ((a xor b) shr 1)
public fun floorAverage(a: Long, b: Long): Long = (a and b) + ((a xor b) shr 1)
public fun floorAverage(a: Sint, b: Sint): Sint = (a and b) + ((a xor b) shr 1)

public fun lcm(a: Int, b: Int): Int = lcm(a.s, b.s).i
public fun lcm(a: Long, b: Long): Long = lcm(a.s, b.s).l
public fun lcm(a: Sint, b: Sint): Sint = a / gcd(a, b) * b


@JvmName("intLcm")
public fun Iterable<Int>.lcm(): Int = reduce(::lcm)

@JvmName("longLcm")
public fun Iterable<Long>.lcm(): Long = reduce(::lcm)

@JvmName("sintLcm")
public fun Iterable<Sint>.lcm(): Sint = reduce(::lcm)

public fun lcm(vararg e: Int): Int = e.toList().lcm()
public fun lcm(vararg e: Long): Long = e.toList().lcm()

@Suppress("FINAL_UPPER_BOUND")
public fun <TSint : Sint> lcm(vararg e: TSint): Sint = e.toList().lcm()


public fun IntArray.min(): Int = minOrNull()!!
public fun IntArray.max(): Int = maxOrNull()!!

public fun LongArray.min(): Long = minOrNull()!!
public fun LongArray.max(): Long = maxOrNull()!!

public fun DoubleArray.min(): Double = minOrNull()!!
public fun DoubleArray.max(): Double = maxOrNull()!!


public inline fun <C, T : Comparable<T>> Iterable<C>.allMinBy(b: (C) -> T): List<C> {
	if (isEmpty()) return emptyList()
	val min = minBy(b)
	return filter { b(it) == b(min) }
}

public inline fun <C, T : Comparable<T>> Iterable<C>.allMaxBy(b: (C) -> T): List<C> {
	if (isEmpty()) return emptyList()
	val max = maxBy(b)
	return filter { b(it) == b(max) }
}

public fun <T : Comparable<T>> Iterable<T>.allMin(): List<T> = allMinBy { it }
public fun <T : Comparable<T>> Iterable<T>.allMax(): List<T> = allMaxBy { it }
public inline fun <C, T : Comparable<T>> Iterable<C>.allMinOf(b: (C) -> T): List<T> = map(b).allMin()
public inline fun <C, T : Comparable<T>> Iterable<C>.allMaxOf(b: (C) -> T): List<T> = map(b).allMax()

public inline fun <C, T : Comparable<T>> Array<C>.minBy(b: (C) -> T): C = minByOrNull(b)!!
public inline fun <C, T : Comparable<T>> Array<C>.maxBy(b: (C) -> T): C = maxByOrNull(b)!!

public inline fun <C, T : Comparable<T>> Array<C>.allMinBy(b: (C) -> T): List<C> {
	if (isEmpty()) return emptyList()
	val min = minBy(b)
	return filter { b(it) == b(min) }
}

public inline fun <C, T : Comparable<T>> Array<C>.allMaxBy(b: (C) -> T): List<C> {
	if (isEmpty()) return emptyList()
	val max = maxBy(b)
	return filter { b(it) == b(max) }
}

public inline fun <C : Comparable<C>> IntArray.minBy(b: (Int) -> C): Int = minByOrNull(b)!!
public inline fun <C : Comparable<C>> IntArray.maxBy(b: (Int) -> C): Int = maxByOrNull(b)!!

public inline fun <C : Comparable<C>> IntArray.allMinBy(b: (Int) -> C): List<Int> {
	if (isEmpty()) return emptyList()
	val min = minBy(b)
	return filter { b(it) == b(min) }
}

public inline fun <C : Comparable<C>> IntArray.allMaxBy(b: (Int) -> C): List<Int> {
	if (isEmpty()) return emptyList()
	val max = maxBy(b)
	return filter { b(it) == b(max) }
}

public inline fun <C : Comparable<C>> LongArray.minBy(b: (Long) -> C): Long = minByOrNull(b)!!
public inline fun <C : Comparable<C>> LongArray.maxBy(b: (Long) -> C): Long = maxByOrNull(b)!!

public inline fun <C : Comparable<C>> LongArray.allMinBy(b: (Long) -> C): List<Long> {
	if (isEmpty()) return emptyList()
	val min = minBy(b)
	return filter { b(it) == b(min) }
}

public inline fun <C : Comparable<C>> LongArray.allMaxBy(b: (Long) -> C): List<Long> {
	if (isEmpty()) return emptyList()
	val max = maxBy(b)
	return filter { b(it) == b(max) }
}

public inline fun <C : Comparable<C>> DoubleArray.minBy(b: (Double) -> C): Double = minByOrNull(b)!!
public inline fun <C : Comparable<C>> DoubleArray.maxBy(b: (Double) -> C): Double = maxByOrNull(b)!!

public inline fun <C : Comparable<C>> DoubleArray.allMinBy(b: (Double) -> C): List<Double> {
	if (isEmpty()) return emptyList()
	val min = minBy(b)
	return filter { b(it) == b(min) }
}

public inline fun <C : Comparable<C>> DoubleArray.allMaxBy(b: (Double) -> C): List<Double> {
	if (isEmpty()) return emptyList()
	val max = maxBy(b)
	return filter { b(it) == b(max) }
}

public inline fun <K, V, T : Comparable<T>> Map<K, V>.minBy(b: (Map.Entry<K, V>) -> T): Map.Entry<K, V> = minByOrNull(b)!!
public inline fun <K, V, T : Comparable<T>> Map<K, V>.maxBy(b: (Map.Entry<K, V>) -> T): Map.Entry<K, V> = maxByOrNull(b)!!

public inline fun <K, V, T : Comparable<T>> Map<K, V>.allMinBy(b: (Map.Entry<K, V>) -> T): Map<K, V> {
	if (isEmpty()) return emptyMap()
	val min = minBy(b)
	return filter { b(it) == b(min) }
}

public inline fun <K, V, T : Comparable<T>> Map<K, V>.allMaxBy(b: (Map.Entry<K, V>) -> T): Map<K, V> {
	if (isEmpty()) return emptyMap()
	val max = maxBy(b)
	return filter { b(it) == b(max) }
}

@JvmName("minMaxVararg")
public fun <T : Comparable<T>> minMax(vararg e: T): Pair<T, T> = e.min() to e.max()
public fun <T : Comparable<T>> Iterable<T>.minMax(): Pair<T, T> = min() to max()
public fun <T : Comparable<T>> Array<T>.minMax(): Pair<T, T> = min() to max()
public fun IntArray.minMax(): Pair<Int, Int> = min() to max()
public fun LongArray.minMax(): Pair<Long, Long> = min() to max()
public fun DoubleArray.minMax(): Pair<Double, Double> = min() to max()

@JvmName("minMaxIRIntsVararg")
public fun minMaxRange(vararg e: Int): IntRange = e.min()..e.max()

@JvmName("minMaxIRInts")
public fun Iterable<Int>.minMaxRange(): IntRange = min()..max()

@JvmName("minMaxIRInts")
public fun Array<Int>.minMaxRange(): IntRange = min()..max()

@JvmName("minMaxIRInts")
public fun IntArray.minMaxRange(): IntRange = min()..max()

@JvmName("minMaxIRLongsVararg")
public fun minMaxRange(vararg e: Long): LongRange = e.min()..e.max()

@JvmName("minMaxIRLongs")
public fun Iterable<Long>.minMaxRange(): LongRange = min()..max()

@JvmName("minMaxIRLongs")
public fun Array<Long>.minMaxRange(): LongRange = min()..max()

@JvmName("minMaxIRLongs")
public fun LongArray.minMaxRange(): LongRange = min()..max()


@Suppress("FINAL_UPPER_BOUND")
@JvmName("minMaxIRSintsVararg")
public fun <TSint : Sint> minMaxRange(vararg e: TSint): SintRange = e.min()..e.max()

@JvmName("minMaxIRSints")
public fun Iterable<Sint>.minMaxRange(): SintRange = min()..max()

@JvmName("minMaxIRSints")
public fun Array<Sint>.minMaxRange(): SintRange = min()..max()

public inline fun <T> Iterable<T>.minMaxRangeOf(mapping: (T) -> Sint): SintRange = minOf(mapping)..maxOf(mapping)

public fun Int.pow(x: Int): Int = this.s.pow(x).i

public fun Long.pow(x: Int): Long = this.s.pow(x.s).l
public fun Long.pow(x: Long): Long = this.s.pow(x.s).l

public fun Long.powMod(x: Int, y: Long): Long = this.s.powMod(x.s, y.s).l

public fun Int.primeFactors(): List<Pair<Int, Int>> {
	require(this > 0) { "$this has no prime factorization" }
	val factors = mutableListOf<Pair<Int, Int>>()
	var n = this
	for (i in listOf(2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47, 53, 59, 61, 67, 71, 73, 79, 83, 89, 97) + (101..ceil(1 + sqrt(n.toDouble())).toInt() step 2)) {
		var count = 0
		while (n % i == 0) {
			count++
			n /= i
		}
		if (count > 0) factors.add(i to count)
	}
	// at most one prime factor exceeds the square root
	if (n > 1) factors.add(n to 1)
	return factors
}

public fun Int.allDivisors(): List<Int> {
	val factors = primeFactors()
	var divisors = listOf(1)

	for ((factor, count) in factors) {
		divisors = divisors.flatMap { d -> (0..count).map { d * factor.pow(it) } }
	}

	return divisors
}

public infix fun Int.mod(base: Int): Int = (this.s mod base.s).i
public infix fun Long.mod(base: Int): Int = (this.s mod base.s).i
public infix fun Long.mod(base: Long): Long = (this.s mod base.s).l


public fun Int.modInv(base: Int): Int {
	val (g, x, _) = egcd(this, base)
	if (g != 1) throw IllegalArgumentException("No inverse")
	return x mod base
}

public fun Int.modInv(base: Int, target: Int): Int {
	val (g, x, _) = egcd(this, base)
	if (target divBy g) return x * (target / g) mod base
	throw IllegalArgumentException("No inverse")
}

public fun Long.modInv(base: Long): Long {
	val (g, x, _) = egcd(this, base)
	if (g != 1L) throw IllegalArgumentException("No inverse")
	return x mod base
}

public fun Long.modInv(base: Long, target: Long): Long {
	val (g, x, _) = egcd(this, base)
	if (target divBy g) return x * (target / g) mod base
	throw IllegalArgumentException("No inverse")
}

public infix fun Int.divBy(other: Int): Boolean = this mod other == 0
public infix fun Int.divBy(other: Long): Boolean = this.toLong() divBy other
public infix fun Int.divBy(other: Sint): Boolean = this.s divBy other
public infix fun Long.divBy(other: Int): Boolean = this divBy other.toLong()
public infix fun Long.divBy(other: Long): Boolean = this mod other == 0L
public infix fun Long.divBy(other: Sint): Boolean = this.s divBy other
public infix fun Sint.divBy(other: Int): Boolean = this divBy other.s
public infix fun Sint.divBy(other: Long): Boolean = this divBy other.s
public infix fun Sint.divBy(other: Sint): Boolean = this.l divBy other.l


private var crtWarning = false

@JvmName("crtIntInt")
public fun crt(values: List<Pair<Int, Int>>): Sint = crt(values.map { it.first.s to it.second.s })

@JvmName("crtSintInt")
public fun crt(values: List<Pair<Sint, Int>>): Sint = crt(values.map { it.first to it.second.s })

@JvmName("crtIntSint")
public fun crt(values: List<Pair<Int, Sint>>): Sint = crt(values.map { it.first.s to it.second })
public fun crt(values: List<Pair<Sint, Sint>>): Sint = crtE(values).first

public fun crtE(values: List<Pair<Sint, Sint>>): Pair<Sint, Sint> {
	if (!crtWarning) {
		for ((a, b) in values) {
			if (a !in 0 until b) {
				println("CRT Warning: $a !in 0 until $b")
				crtWarning = true
				break
			}
		}
	}

	var (a1, m1) = 0.s to 1.s
	for ((a2, m2) in values) {
		// generalized CRT: the moduli don't need to be coprime
		val g = gcd(m1, m2)
		if (!((a2 - a1) divBy g)) throw IllegalArgumentException("Not solvable")
		val m2g = m2 / g
		val k = ((a2 - a1) / g mod m2g) * ((m1 / g) mod m2g).modInv(m2g) mod m2g
		a1 += m1 * k
		m1 *= m2g
		a1 = a1 mod m1
	}
	return a1 to m1
}

/**
 * The biggest integer r such that `r * r <= value`
 */
public fun Sint.rootFloor(): Sint {
	require(this >= 0)
	return bsLast(lower = 0.s) { it * it <= this }
}

/**
 * The smallest integer r such that `r * r >= value`
 */
public fun Sint.rootCeil(): Sint {
	require(this >= 0)
	return bsFirst(lower = 0.s) { it * it >= this }
}
