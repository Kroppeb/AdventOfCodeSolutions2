package me.kroppeb.aoc.helpers

/**
 * Applies [step] until it returns a value equal to its input, and returns that stable value.
 * [step] must return a new value: a step that mutates and returns its argument stops after one round.
 * For mutating loops, use [untilStable] or [repeatWhileChanged].
 */
public inline fun <T> T.fixedPoint(step: (T) -> T): T {
	var current = this
	while (true) {
		val next = step(current)
		if (next == current) return next
		current = next
	}
}

/** Like [fixedPoint], but stops once [key] of the value stops changing, e.g. `fixedPointBy({ it.size }) { … }`. */
public inline fun <T> T.fixedPointBy(key: (T) -> Any?, step: (T) -> T): T {
	var current = this
	var currentKey = key(current)
	while (true) {
		val next = step(current)
		val nextKey = key(next)
		if (nextKey == currentKey) return next
		current = next
		currentKey = nextKey
	}
}

/** Runs [body] until it returns false ("nothing changed"). Returns the number of rounds that did change something. */
public inline fun repeatWhileChanged(body: () -> Boolean): Int {
	var rounds = 0
	while (body()) rounds++
	return rounds
}

public class Stability {
	@PublishedApi
	internal var changed: Boolean = false

	/** Marks this round as having changed something. */
	public fun changed() {
		changed = true
	}

	/** Marks this round as changed when [did] is true, e.g. `changed(seen.add(p))`. Returns [did]. */
	public fun changed(did: Boolean): Boolean {
		if (did) changed = true
		return did
	}
}

/**
 * Reruns [body] until a round calls no `changed()`; replaces the `var c = true; while (c) { c = false; … c = true }` pattern.
 * Returns the number of rounds that changed something.
 *
 * ```
 * untilStable {
 *     for (p in todo) if (canResolve(p)) { resolve(p); changed() }
 * }
 * ```
 */
public inline fun untilStable(body: Stability.() -> Unit): Int {
	var rounds = 0
	while (true) {
		val s = Stability()
		s.body()
		if (!s.changed) return rounds
		rounds++
	}
}
