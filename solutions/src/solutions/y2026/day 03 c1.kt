@file:Suppress("PackageDirectoryMismatch", "UnusedImport")

package solutions.y2026.d03c1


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
	var inp = getLines(2026, 3)
	var hob = inp.grid()

	hob.filter { it.v == '#' }.flatMap {
		it.easts().filter { it.v == '#' }.map { l -> it to l }
	}.count { (tl, tr) ->
		val s = tr - tl
		val bl = tl.offsetOrNull(s.rotateClock()) ?: return@count false
		val br = tr.offsetOrNull(s.rotateClock()) ?: return@count false

		bl.v == '#' && br.v == '#'
	} log 1
}

private fun part2() {
	var inp = getLines(2026, 3)
	var hob = inp.grid()

	hob.filter { it.v == '#' }.orderedPairWise().count { (tl, tr) ->
		val s = tr - tl
		val bl = tl.offsetOrNull(s.rotateClock()) ?: return@count false
		val br = tr.offsetOrNull(s.rotateClock()) ?: return@count false

		bl.v == '#' && br.v == '#'
	} / 4 log 2
}

fun main() {
	println("Day 3: ")
	part1()
	part2()
}
