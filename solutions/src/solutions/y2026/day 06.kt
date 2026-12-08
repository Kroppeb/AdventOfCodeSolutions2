@file:Suppress("PackageDirectoryMismatch", "UnusedImport")

package solutions.y2026.d06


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
import log


private val xxxxx = Clock(6, 3)
//private val xxxxy = YCombSettings.useMemoization(true)
//private val xxxxt = InputSettings.useExample(0)
//private val xxxxz = LoggerSettings.logNonAnswers(false)



//@SkipOverflowChecks
//@SkipDestructuringChecks
private fun part1() {
	var inp = getLines(2026, 6)
	var hob = inp.posSints() log 0

	var gg =buildGraph {
		for (sints in hob) {

			sints.b().forEach { t ->
				sints.h() to t log 0
				this.connect(
					sints.h(),
					t,
					1.s
				)

				this.connect(
					t,
					sints.h(),
					1.s
				)
			}
		}
	}

	while (true) {
		gg.nodes.map { it.neighbours.size }.counter().counts log 0
		val p = gg.nodes.filter { it.neighbours.size == 4 }.toSet()
		if (p.size <= 0) {
			gg.nodes.map{it.value to it.neighbours.size} log 0
			return
		}
		if (p.size <= 1) {
			p.h().value log 1
			return
		}
		gg = buildGraph { gg.nodes.filter { it in p }.forEach { f ->
			f.neighbours.filter { it.first in p }.forEach { t -> this.connect(f.value, t.first.value, 1.s) }

		} }
//		gg.nodes.map { it.neighbours.size }.counter().counts log 0

	}

}

//@SkipOverflowChecks
//@SkipDestructuringChecks
private fun part2() {
	var inp = getLines(2026, 6)

	var hob = inp.posSints() log 0

	var gg =buildGraph {
		for (sints in hob) {

			sints.b().forEach { t ->
				sints.h() to t log 0
				this.connect(
					sints.h(),
					t,
					1.s
				)

				this.connect(
					t,
					sints.h(),
					1.s
				)
			}
		}
	}

	val d1 = gg.get(1.s).pathTo(gg.get(2026.s)).bfs{it.neighbours.map { it.first }}!!.length.s log "x1"
	val d2 = gg.get(2.s).pathTo(gg.get(2026.s)).bfs{it.neighbours.map { it.first }}!!.length.s log "x1"
	val d3 = gg.get(3.s).pathTo(gg.get(2026.s)).bfs{it.neighbours.map { it.first }}!!.length.s  log "x1"


	val xv = gg.get(1.s).pathTo(gg.get(3.s)).dijkstraAll{it.neighbours}!!

	val pm = xv.getAllPaths().flatMap { it }.counter().counts.filter { (k,v) -> v == 1 }.map { it.key.value  } log 0
	val h = pm.find {
		gg.get(1.s).pathTo(gg.get(it)).bfs{it.neighbours.map { it.first }}!!.length == 5
	}!!

	val d4 = gg[h].pathTo(gg.get(2026.s)).bfs{it.neighbours.map { it.first }}!!.length.s log "x1"

	gg.get(h).pathTo(gg.get(2026.s)).dijkstraAll{it.neighbours}.totalCount log "vv"

	listOf(3 toP 4).flatMap { listOf(it, it.x toP -it.y) }.flatMap { listOf(it, -it.x toP it.y) }.flatMap { listOf(it, it.y toP it.x) }.map{
		it + (47 toP 35)
	}.filter { it.manDistTo(56 toP 35) == d3 }.filter { it.manDistTo(29 toP 59) == d2 } log 0
//	fun ffff(start: Point, d: Sint): List<Point> {
//		val seen = start.g().toMutableList()
//		var queue = seen.toMutableList()
//		var nextQueue = mutableListOf<Point>()
//		val back = mutableMapOf<Point, Point>()
//		var dist = -1.s
//
//		while (queue.isNotEmpty()) {
////		if (dist % 100 == 0)
////			println("dist:$dist, seen: ${seen.size}, queue: ${queue.size}")
//			dist++
//			if(dist == d) {
//				return queue.toList()
//			}
//			for (current in queue) {
//				if (current.manDistTo(start) == d) {
//					continue
//				}
//
//				for (i in current.getQuadNeighbours()) {
//					if (seen.add(i)) {
//						nextQueue.add(i)
//						back[i] = current
//					}
//				}
//			}
//			val p = nextQueue
//			nextQueue = queue
//			queue = p
//			nextQueue.clear()
//		}
//		null!!
//	}
//
//	ffff(11 toP 20, d1) log 0
//	val xx = ffff(47 toP 30, d1) intersect ffff(29 toP 59, d2) intersect ffff(56 toP 35, d3)
////	val xx = ffff(11 toP 20, d1) intersect ffff(10 toP 22, d2) intersect ffff(12 toP 20, d3)
//	xx log 1

}

fun main() {
	println("Day 6: ")
	part1()
	part2()
}
