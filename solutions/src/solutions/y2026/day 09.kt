@file:Suppress("PackageDirectoryMismatch", "UnusedImport")

package solutions.y2026.d09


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
import kotlin.collections.contains


private val xxxxx = Clock(6, 3)
//private val xxxxy = YCombSettings.useMemoization(true)
//private val xxxxt = InputSettings.useExample(6)
//private val xxxxz = LoggerSettings.logNonAnswers(false)

//@SkipOverflowChecks
//@SkipDestructuringChecks
private fun part1() {
	var inp = getLines(2026, 9)
	var hob = inp.grid() log 0

	var known = hob.associateWith { b -> when(b.v) {
		'#' -> mutableSetOf()
		'|' -> mutableSetOf(b.up!!, b.down!!)
		'-' -> mutableSetOf(b.right!!, b.left!!)
		'F' -> mutableSetOf(b.right!!, b.down!!)
		'L' -> mutableSetOf(b.right!!, b.up!!)
		'J' -> mutableSetOf(b.up!!, b.left!!)
		'7' -> mutableSetOf(b.down!!, b.left!!)
		'.' -> mutableSetOf()
		else -> error("?")
	} }

	var options = hob.associateWith { b -> when(b.v) {
		'.' -> b.getQuadNeighbours().toMutableSet()
		else -> mutableSetOf()
	} }

	for ((k, cs) in known) {
		if (k.v == '#') {
			for (point in k.getQuadNeighbours()) {
				options[point]!!.remove(k)
			}
		} else if (cs.size > 0) {
			for (point in k.getQuadNeighbours()) {
				if (point !in cs) {
					options[point]!!.remove(k)
				}
			}
		}
	}

	for ((k, vs) in options) {
		var cs = known[k]!!
		if (cs.size + vs.size == 2) {
			cs += vs
			for (point in cs) {
				options[point]!!.remove(k)
				known[point]!!.add(k)
			}
			vs.clear()
		}
	}

	var c = true
	while(c) {
		c = false
		for ((k, vs) in options) {
			if (vs.size == 0){
				continue
			}

			var cs = known[k]!!
			if (cs.size + vs.size == 2) {
				cs += vs
				for (point in vs) {
					options[point]!!.remove(k)
					known[point]!!.add(k)
				}
				vs.clear()
				c = true
			}

			if (cs.size == 2) {
				for (point in vs) {
					options[point]!!.remove(k)
				}
				vs.clear()
				c = true
			}
		}
	}
	known.entries.map { (k,v) ->
		v to options[k] log when {
			k.up in v && k.down in v -> '|'
			k.left in v && k.right in v -> '-'
			k.down in v && k.right in v -> 'F'
			k.down in v && k.left in v -> '7'
			k.up in v && k.right in v -> 'L'
			k.up in v && k.left in v -> 'J'
			else -> k.v
		}
	}

	known.entries.sumOf { (k,v) ->
//		v to options[k] log 0
		when {
			k.up in v && k.down in v -> 2
			k.left in v && k.right in v -> 3
			k.down in v && k.right in v -> 5
			k.down in v && k.left in v -> 7
			k.up in v && k.right in v -> 11
			k.up in v && k.left in v -> 13
			else -> 0
		}.s * (k.p.x + 1 + (k.p.y ) * 1000)

	} log 1



}
//@SkipOverflowChecks
//@SkipDestructuringChecks
private fun part2() {
	var inp = getLines(2026, 9)
	var hob = inp.grid() log 0

	var known = hob.associateWith { b ->
		when (b.v) {
			'#' -> mutableSetOf()
			'|' -> mutableSetOf(b.up!!, b.down!!)
			'-' -> mutableSetOf(b.right!!, b.left!!)
			'F' -> mutableSetOf(b.right!!, b.down!!)
			'L' -> mutableSetOf(b.right!!, b.up!!)
			'J' -> mutableSetOf(b.up!!, b.left!!)
			'7' -> mutableSetOf(b.down!!, b.left!!)
			'.' -> mutableSetOf()
			else -> error("?")
		}
	}

	var options = hob.associateWith { b ->
		when (b.v) {
			'.' -> b.getQuadNeighbours().toMutableSet()
			else -> mutableSetOf()
		}
	}

	for ((k, cs) in known) {
		if (k.v == '#') {
			for (point in k.getQuadNeighbours()) {
				options[point]!!.remove(k)
			}
		} else if (cs.size > 0) {
			for (point in k.getQuadNeighbours()) {
				if (point !in cs) {
					options[point]!!.remove(k)
				}
			}
		}
	}

	for ((k, vs) in options) {
		var cs = known[k]!!
		if (cs.size + vs.size == 2) {
			cs += vs
			for (point in cs) {
				options[point]!!.remove(k)
				known[point]!!.add(k)
			}
			vs.clear()
		}
	}

	var xx = true
	while (xx) {
		xx = false
		var c = true
		while (c) {
			c = false
			for ((k, vs) in options) {
				if (vs.size == 0) {
					continue
				}

				var cs = known[k]!!
				if (cs.size + vs.size == 2) {
					cs += vs
					for (point in vs) {
						options[point]!!.remove(k)
						known[point]!!.add(k)
					}
					vs.clear()
					c = true
				}

				if (cs.size == 2) {
					for (point in vs) {
						options[point]!!.remove(k)
					}
					vs.clear()
					c = true
				}
			}
		}

		val uf = UnionFind<BGP<Char>>()
		for ((k, cs) in known) {
			for (point in cs) {
				uf.join(k, point)
			}
		}
		for (xxs in uf.getAllGroups().values.map { it as List<BGP<Char>> }.map { it.toSet() }) {
			val ps = xxs.filter { known[it]!!.size == 1}
			if (ps.size == 2) {
				val (a,b) = ps
				if(a in b.getQuadNeighbours()) {
					options[a]!!.remove(b)
					options[b]!!.remove(a)
					xx = true
				}
			}
		}
	}
//	known.entries.map { (k,v) ->
//		v to options[k] log when {
//			k.up in v && k.down in v -> '|'
//			k.left in v && k.right in v -> '-'
//			k.down in v && k.right in v -> 'F'
//			k.down in v && k.left in v -> '7'
//			k.up in v && k.right in v -> 'L'
//			k.up in v && k.left in v -> 'J'
//			else -> k.v
//		}
//	}

	known.entries.sumOf { (k, v) ->
//		v to options[k] log 0
		when {
			k.up in v && k.down in v -> 2
			k.left in v && k.right in v -> 3
			k.down in v && k.right in v -> 5
			k.down in v && k.left in v -> 7
			k.up in v && k.right in v -> 11
			k.up in v && k.left in v -> 13
			else -> 0
		}.s * (k.p.x + 1 + (k.p.y) * 1000)

	} log 2


}

fun main() {
	println("Day 9: ")
	part1()
	part2()
}
