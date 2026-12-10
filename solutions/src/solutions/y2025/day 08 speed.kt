@file:Suppress("PackageDirectoryMismatch", "UnusedImport")

package solutions.y2025.d08s


/*

import me.kroppeb.aoc.helpers.*
import me.kroppeb.aoc.helpers.collections.*
import me.kroppeb.aoc.helpers.collections.list.*
import me.kroppeb.aoc.helpers.collections.extensions.*
import me.kroppeb.aoc.helpers.graph.*
import me.kroppeb.aoc.helpers.grid.*
import me.kroppeb.aoc.helpers.point.*
import me.kroppeb.aoc.helpers.sint.*
import itertools.*
import java.util.Comparator
import java.util.ArrayDeque
import java.util.PriorityQueue
import kotlin.*
import kotlin.annotation.*
import kotlin.collections.*
import kotlin.comparisons.*
import kotlin.io.*
import kotlin.ranges.*
import kotlin.sequences.*
import kotlin.text.*
import kotlin.math.*

 */

import log
import itertools.*
import me.kroppeb.aoc.helpers.*
import me.kroppeb.aoc.helpers.collections.*
import me.kroppeb.aoc.helpers.collections.list.*
import me.kroppeb.aoc.helpers.collections.extensions.*
import me.kroppeb.aoc.helpers.graph.*
import me.kroppeb.aoc.helpers.grid.*
import me.kroppeb.aoc.helpers.point.*
import me.kroppeb.aoc.helpers.sint.*
import java.util.Comparator
import java.util.ArrayDeque
import java.util.PriorityQueue
import kotlin.*
import kotlin.annotation.*
import kotlin.collections.*
import kotlin.comparisons.*
import kotlin.io.*
import kotlin.math.*
import kotlin.ranges.*
import kotlin.sequences.*
import kotlin.system.exitProcess
import kotlin.text.*
import com.sschr15.aoc.annotations.SkipOverflowChecks
import com.sschr15.aoc.annotations.Memoize
import com.sschr15.aoc.annotations.SkipDestructuringChecks
import kotlin.system.measureNanoTime


private val xxxxx = Clock(6, 3)
//private val xxxxy = YCombSettings.useMemoization(true)
//private val xxxxz = LoggerSettings.logNonAnswers(false)


private fun part2() {
	var inp = getLines(2025, 8)
	var hob = inp.sints().map { it.point3D() }
	val rev = hob.withIndex().associate { it.value to it.index }

	var mm1 = mutableMapOf<Point3D, MutableMap<Point3D, Sint>>()
	measureNanoTime {
		hob.pairWise().forEach { (a, b) ->
			val d = a.sqrDistTo(b)
			mm1.getOrPut(a) { mutableMapOf() }[b] = d
			mm1.getOrPut(b) { mutableMapOf() }[a] = d
		}
	} / 1_000_000.0 log "calc"

	val uf = UnionFind(hob)

	var count = 0.s
	measureNanoTime {
		for ((a, edges) in mm1.entries) {
			if (uf.join(a, edges.minByValue())) {
				count++
			}
		}
	} / 1_000_000.0 log "pre1"
	count log "count 1"
	uf.getAllGroups().values.map { it.size }.sortedDescending().take(10) log "counts 1"

	while (true) {
		val mm = mutableMapOf<Point3D, MutableMap<Point3D, Sint>>()
		measureNanoTime {
			for ((a, edges) in mm1) {
				val ar = uf.getRoot(a).item as Point3D
				for ((b, d) in edges) {
					val br = uf.getRoot(b).item as Point3D
					if (br == ar) continue
					mm.getOrPut(ar) { mutableMapOf() }.merge(br, d, ::minOf)
				}
			}

		} / 1_000_000.0 log "mm  "
		mm1 = mm

		measureNanoTime {
			for ((a, edges) in mm.entries) {
				if (uf.join(a, edges.minByValue())) {
					count++
				}
			}
		} / 1_000_000.0 log "pre2"
		count log "count 2"
		uf.getAllGroups().values.map { it.size }.sortedDescending().take(10) log "counts 2"

		if (count == 999.s) {
			"Bye" log 2
			return
		}
	}

	val data = PriorityQueue<Pair<Point3D, Point3D>>(Comparator.comparing { (a, b) -> a.sqrDistTo(b) })
	measureNanoTime {

		data.addAll(hob.pairWise().filter { (a, b) -> !uf.areJoined(a, b) })  // :[
	} / 1_000_000.0 log "queue"

	measureNanoTime {
		while (true) {
			val (a, b) = data.poll() ?: break

			if (uf.join(a, b)) { //returns true if new join
				count++
			}
			if (count == 999.s) {
				a.x * b.x log 2
				break
			}
		}
	} / 1_000_000.0 log "iter"

}


fun main() {
	println("Day  8: ")
	repeat(10) {
		measureNanoTime {
			part2()
		}.let { println(it / 1_000_000_000.0) }
	}

}
