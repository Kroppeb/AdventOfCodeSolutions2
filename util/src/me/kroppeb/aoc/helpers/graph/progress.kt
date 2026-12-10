package me.kroppeb.aoc.helpers.graph

public object SearchSettings {
	/** A search (bfs, dijkstra, aStar, floodFill, …) that runs longer than this starts printing progress to stderr. null: never. */
	public var progressAfterMs: Long? = 1000

	/** Time between progress lines when the depth doesn't change. */
	public var progressEveryMs: Long = 1000

	/** Once printing, every new depth (a new BFS layer, a new Dijkstra cost) gets a line, but at most this often. */
	public var newDepthEveryMs: Long = 100
}

/**
 * Progress reporting for the search loops. Prints nothing until the search has run [SearchSettings.progressAfterMs].
 * After that it prints each new depth as soon as it starts (so a BFS frontier that doubles every layer shows up line by
 * line), and otherwise a line every [SearchSettings.progressEveryMs]. The heap figure shows an OutOfMemoryError coming.
 */
@PublishedApi
internal class SearchProgress(private val name: String, private val depthName: String) {
	private val start = System.nanoTime()
	private val printFrom = SearchSettings.progressAfterMs?.let { start + it * 1_000_000 } ?: Long.MAX_VALUE
	private var nextTimed = printFrom
	private var lastPrint = Long.MIN_VALUE / 2
	private var steps = 0L
	private var lastDepthL = Long.MIN_VALUE
	private var lastDepthD = Double.NaN

	fun tick(depth: Long, seen: Int, queue: Int) {
		steps++
		if (depth != lastDepthL) {
			lastDepthL = depth
			if (newDepthDue()) print(depth.toString(), seen, queue)
		} else if (steps and 63L == 0L && timedDue()) print(depth.toString(), seen, queue)
	}

	fun tick(depth: Double, seen: Int, queue: Int) {
		steps++
		if (depth != lastDepthD) {
			lastDepthD = depth
			if (newDepthDue()) print("%.3f".format(depth), seen, queue)
		} else if (steps and 63L == 0L && timedDue()) print("%.3f".format(depth), seen, queue)
	}

	/** For searches without a depth, like floodFill. */
	fun tick(seen: Int, queue: Int) {
		steps++
		if (steps and 63L == 0L && timedDue()) print(null, seen, queue)
	}

	private fun newDepthDue(): Boolean {
		if (printFrom == Long.MAX_VALUE) return false
		val now = System.nanoTime()
		return now >= printFrom && now - lastPrint >= SearchSettings.newDepthEveryMs * 1_000_000
	}

	private fun timedDue(): Boolean = System.nanoTime() >= nextTimed

	private fun print(depth: String?, seen: Int, queue: Int) {
		val now = System.nanoTime()
		lastPrint = now
		nextTimed = now + SearchSettings.progressEveryMs * 1_000_000
		val rt = Runtime.getRuntime()
		val usedGb = (rt.totalMemory() - rt.freeMemory()) / 1e9
		val maxGb = rt.maxMemory() / 1e9
		val d = if (depth == null) "" else "$depthName $depth, "
		System.err.println(
			"[%s %.1fs] %sseen %,d, queue %,d, steps %,d, heap %.1f/%.1f GB".format(
				name, (now - start) / 1e9, d, seen, queue, steps, usedGb, maxGb
			)
		)
	}
}
