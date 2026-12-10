@file:Suppress("PackageDirectoryMismatch", "UnusedImport")

package solutions.y2026.d10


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
//private val xxxxt = InputSettings.useExample(6)
//private val xxxxz = LoggerSettings.logNonAnswers(false)


//@SkipOverflowChecks
//@SkipDestructuringChecks
private fun part1() {
	var inp = getLines(2026, 10)
	var hob2 = inp log 0

	hob2.splitOnEmpty().map{it.grid()}.map { hob ->

		var rob = hob.filter { it.v == '@' }
		var she = hob.filter { it.v == 'S' }.toSet()

		rob.map { it pathTo { it in she } bfs { it.getQuadNeighbours().filter { it.v != '#' } } }.sumOf { it!!.length }
	}.productOf{it} log 1

}

//@SkipOverflowChecks
//@SkipDestructuringChecks
private fun part2() {
	var inp = getLines(2026, 10)
	var hob2 = inp log 0

	hob2.splitOnEmpty().map{it.grid()}.map { hob ->

		var rob = hob.filter { it.v == '@' }
		var she = hob.filter { it.v == 'S' }.toSet()

		var dist = bfsDistancesL(she) {
			it.getQuadNeighbours().filter { it.v != '#' }
		}


		val x = dijkstra(rob, { it.all{it in she} }) { xs ->
//			xs log 0
			var st = xs.maxOf{dist[it]!!}
			Point.DIRS.map { o ->

				var ps = xs.map { (it.offsetOrNull(o) ?: it).let { x -> if (x.v == '#') it else x } }
//				repeatWhileChanged {
//					if (ps.toSet().size != ps.size){
//						ps.toSet().size to ps.size log "?"
//						var ct = ps.counter()
//						ps = xs.zip(ps).map { (a,b)-> if(ct.counts[b]!! > 1) a else b }
//						true
//					} else {
//						false
//					}
//				}
				val px = ps.maxOf { dist[it]!! }
				ps to px - st + 1

//				ps to when((ps[0] - xs[0]).x + (ps[0] - xs[0]).y){
//					0.s -> 1.s
//					1.s -> 0.s
//					-1.s -> 2.s
//					else -> no()
//				}
			}
		}
		x!!.length  log 0
	}.productOf{it} log 2

}

fun main() {
	println("Day 10: ")
	part1()
	part2()
}
