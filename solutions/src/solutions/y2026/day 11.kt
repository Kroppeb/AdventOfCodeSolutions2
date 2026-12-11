@file:Suppress("PackageDirectoryMismatch", "UnusedImport")

package solutions.y2026.d11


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
	var inp = getLines(2026, 11)
	var hob = inp.map{it.split(" ")} log 0

	var acc = 2026.s

	for (l in hob){
		l log 0
		if (l.size == 9) {
			var b =
			if (l[7] == "<"){
				acc < l[8].s
			}else if (l[7] == ">"){
				acc > l[8].s
			} else  {
no()
			}
			if (!b) continue

		}

		if (l[3] == "+") {
			acc += l[4].s
		} else if (l[3] == "-") {
			acc = l[2].s - acc
		} else { no() }
		acc log 0
	}

	acc log 1



}

@SkipOverflowChecks
//@SkipDestructuringChecks
private fun part2() {
	var inp = getLines(2026, 11)
	var hob = inp.map { it.split(" ") } log 0

	var accs = listOf(2026.s..2026.s)

	for (l in hob.reversed()) {
		l log 0
		accs = accs.flatMap { acc ->
			if (l.size == 9) {
				val app = if (l[3] == "+") {
					((acc.first - l[4].s)..(acc.last - l[4].s))
				} else if (l[3] == "-") {
					((l[2].s - acc.last)..(l[2].s - acc.first))
				} else {
					no()
				}


				(if (l[8.s].s in acc) {
					((l[8.s].s)..(l[8.s].s)).fracture(acc)
				} else {
					acc.g()
				}).flatMap { acc ->
					buildList {


						if (
							if (l[7] == "<") {
								acc.first < l[8].s
							} else if (l[7] == ">") {
								acc.first > l[8].s
							} else {
								no()
							}
						) {

						} else {
							add(acc)
						}


					}
				} +


					(if (l[8.s].s in app) {
						((l[8.s].s)..(l[8.s].s)).fracture(app)
					} else {
						app.g()
					}).flatMap { app ->
						buildList {
							if (
								if (l[7] == "<") {
									app.first < l[8].s
								} else if (l[7] == ">") {
									app.first > l[8].s
								} else {
									no()
								}
							) {
								add(app)
							}


						}
					}

			} else {

				if (l[3] == "+") {
					((acc.first - l[4].s)..(acc.last - l[4].s)).g()
				} else if (l[3] == "-") {
					((l[2].s - acc.last)..(l[2].s - acc.first)).g()
				} else {
					no()
				}
			}

		}.unions().also { it.size log 0 }

	}

	accs.sumOf { it.sizeS } log 2


}

fun main() {
	println("Day 11: ")
	part1()
	part2()
}
