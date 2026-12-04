@file:Suppress("PackageDirectoryMismatch", "UnusedImport")

package solutions.y2026.d04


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
	var inp = getLines(2026, 4)
	var hob = inp log 0

	hob.map{ bb ->

		(1..bb.length).find{x ->
			var p = bb.chunked(x)
			p.dropLast(1).pairWise().all { (a, b) -> a.zip(b).all{(x,y) ->
				x == '?' || y == '?' || x == y


			} } && p.dropLast(1).map{it.take(p.last().length)}.all{it.zip(p.last()).all{(x,y) ->
				x == '?' || y == '?' || x == y


			}}
		}!!

	}.log(0).sum() log 1

}
//@SkipOverflowChecks
//@SkipDestructuringChecks
private fun part2() {
	var inp = getLines(2026, 4)
	var hob = inp.join().g() log 0

	hob.map{ bb ->

		(1..bb.length).find{x ->
			var p = bb.chunked(x)
			p.dropLast(1).pairWise().all { (a, b) -> a.zip(b).all{(x,y) ->
				x == '?' || y == '?' || x == y


			} } && p.dropLast(1).map{it.take(p.last().length)}.all{it.zip(p.last()).all{(x,y) ->
				x == '?' || y == '?' || x == y


			}}
		}!!

	}.log(0).sum() log 2

}

fun main() {
	println("Day 4: ")
	part1()
	part2()
}
