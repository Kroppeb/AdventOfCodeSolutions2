@file:Suppress("PackageDirectoryMismatch", "UnusedImport")

package solutions.y2026.d08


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
import me.kroppeb.aoc.helpers.sint.compareTo
import me.kroppeb.aoc.helpers.sint.minus


private val xxxxx = Clock(6, 3)
//private val xxxxy = YCombSettings.useMemoization(true)
//private val xxxxt = InputSettings.useExample(0)
private val xxxxz = LoggerSettings.logNonAnswers(false)


//@SkipOverflowChecks
//@SkipDestructuringChecks
private fun part1() {
	var inp = getLines(2026, 8)
	var hob = inp.map{it.split(" ").last()} log 0

	var p = hob[0].e().mut()
	var st = hob[1].sint() - 1 + 100_000_000_000_000
	var en = st + hob[2].sint() - 1

	var x = 0
	while (p.size < en) {
		p.addAll(p.subList(x, x * 2 + 1).reversed())
		x++
	}

	p.subList(st.i, en.i + 1).join() log 1

}

fun reverseTriangle(s: Sint): Pair<Sint, Sint> {
	// 0 -> 0, 1->1, 2 -> 3
	var sx = s
	for (i in 1..(s+3)){
		if (sx < i){
			return i to sx
		}
		sx -= i
	}
	null!!
}

//@SkipOverflowChecks
//@SkipDestructuringChecks
private fun part2() {
	var inp = getLines(2026, 8)
	var hob = inp.map{it.split(" ").last()} log 0

	var p = hob[0]
	var st = hob[1].sint() - 1 + 100_000_000_000_000
	var en = st + hob[2].sint() - 1

	var x = ""
	for(ix in st..en) {
		var i = ix
		while(i < p.length) {
			val (t,v) = reverseTriangle(i - p.length)log "?" + ix
			i = (t-1) + (t-v-1)
		}
		x += p[i] log 0
	}

	x log 2



}

fun main() {
	println("Day 8: ")
	part1()
	part2()
}
