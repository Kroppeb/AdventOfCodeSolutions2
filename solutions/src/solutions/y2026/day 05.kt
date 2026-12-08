@file:Suppress("PackageDirectoryMismatch", "UnusedImport")

package solutions.y2026.d05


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
	var inp = getLines(2026, 5)
	var hob = inp.h().split(" ").map{it.substring(1, it.length - 1)} log 0

	floodFill("0") {v ->
		hob.map{x -> when{
			x.contains("->") -> x.split2("->").let{(a,b) -> v.replace(a,b)}
			x == "bksp" -> if (v.length == 1) "0" else v.substring(0, v.length-1)
			x == "oct" -> v.sint().l.toString(8)
			x.startsWith("*") -> "${v.sint() * x.sint()}"
			x.startsWith("/") -> "${v.sint() / x.sint()}"
			else -> "${(v + x).s}"
		}}.filter { it.length < 5 }
	}.map{it.sint()}.distinct().sumOf { it.log(0) } log 1



}

//@SkipOverflowChecks
//@SkipDestructuringChecks
private fun part2() {
	var inp = getLines(2026, 5)
	var hob = inp.h().split(" ").map{it.substring(1, it.length - 1)} log 0

	floodFill("0") {v ->
		hob.map{x -> when{
			x.contains("->") -> x.split2("->").let{(a,b) -> v.replace(a,b)}
			x == "bksp" -> if (v.length == 1) "0" else v.substring(0, v.length-1)
			x == "oct" -> v.sint().l.toString(8)
			x.startsWith("*") -> "${v.sint() * x.sint()}"
			x.startsWith("/") -> "${v.sint() / x.sint()}"
			else -> "${(v + x).s}"
		}}.filter { it.length < 5 }
	}.map{it.sint()}.distinct().sumOf { it.log(0) } log 2



}

fun main() {
	println("Day 5: ")
	part1()
	part2()
}
