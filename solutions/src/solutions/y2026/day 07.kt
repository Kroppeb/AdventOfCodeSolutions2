@file:Suppress("PackageDirectoryMismatch", "UnusedImport")

package solutions.y2026.d07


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
	var hob = inp.map { it.split(" ") } log 0


	var loc: MutableMap<String, Point> = mutableMapOf()

	while(true) {
		var newHob = mutableListOf<List<String>>();
		for (v in hob) {
			if (v.size == 4 ){
				loc[v[0]] = v.last().point()
			} else if (v.size == 5) {
				if (v.last() in loc){
					loc[v[0]] = loc[v.last()]!! + v[2].point()
				}else{
					newHob.add(v)
				}
			} else {
				if (v[3] in loc && v[5] in loc) {
					loc[v[0]] = (loc[v[3]]!! + loc[v[5]]!!) / 2
				} else {
					newHob.add(v)
				}
			}
		}
		if ("SHOVEL" in loc){
			loc["SHOVEL"]!! log 1
			return
		}

		if (newHob.size==hob.size) {
			"oh" log "no"
			return
		}
		hob=newHob
	}



}

//@SkipOverflowChecks
//@SkipDestructuringChecks
private fun part2() {
	var inp = getLines(2026, 5)
	var hob = inp.map { it.split(" ") } log 0


	var loc: MutableMap<String, Point> = mutableMapOf()

	while(true) {
		var newHob = mutableListOf<List<String>>();
		for (v in hob) {
			if (v.size == 4 ){
				loc[v[0]] = v.last().point()
			} else if (v.size == 5) {
				if (v.last() in loc){
					loc[v[0]] = loc[v.last()]!! + v[2].point()
				}else{
					newHob.add(v)
				}
			} else {
				if (v[3] in loc && v[5] in loc) {
					loc[v[0]] = (loc[v[3]]!! + loc[v[5]]!!) / 2
				} else {
					newHob.add(v)
				}
			}
		}
		if ("X" in loc){
			loc["x"]!! log 1
			return
		}

		if (newHob.size==hob.size) {
			newHob.size log 0
			"oh" log "no"
			break
		}
		hob=newHob
	}

	var ss = mutableSetOf<String>()
	for (v in hob) {
		if (v.size == 5) {
			ss += v[0]
			ss += v[4]
//			println(v[0] + " -> " + v[4])
		} else {
			ss += v[0]
			ss += v[3]
			ss += v[5]
//			println(v[0] + " -> " + v[3])
//			println(v[0] + " -> " + v[5])
		}
	}

	for (string in ss) {
		println("(declare-const ${string}_X Real)")
		println("(declare-const ${string}_Y Real)")
	}

	for (v in hob) {
		if (v.size == 5) {
			println("(assert (= ${v[0]}_X (+ ${v[4]}_X ${v[2].point().x})))")
			println("(assert (= ${v[0]}_Y (+ ${v[4]}_Y ${v[2].point().y})))")
		} else {
			println("(assert (= (* ${v[0]}_X 2) (+ ${v[3]}_X ${v[5]}_X)))")
			println("(assert (= (* ${v[0]}_Y 2) (+ ${v[3]}_Y ${v[5]}_Y)))")
		}
	}

	for ((k, v) in loc) {
		if (k in ss) {
			println("(assert (= ${k}_X ${v.x}))")
			println("(assert (= ${k}_Y ${v.y}))")
		}
	}


}

fun main() {
	println("Day 5: ")
	part1()
	part2()
}
