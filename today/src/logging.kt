import me.kroppeb.aoc.helpers.InputSettings
import me.kroppeb.aoc.helpers.Loggable
import me.kroppeb.aoc.helpers.projectRoot
import java.awt.Toolkit
import java.awt.datatransfer.Clipboard
import java.awt.datatransfer.StringSelection
import java.time.LocalDateTime


object LoggerSettings {
	internal var logNonAnswers = true
	fun logNonAnswers(log: Boolean) {
		logNonAnswers = log
	}

	/** Non-answer logs per label (`log 0`, `log "x"`, …) after this many are counted but not printed. Answers always print. */
	internal var maxPerLabel = 300
	fun maxPerLabel(max: Int) {
		maxPerLabel = max
	}

	/** Labels beyond this many distinct ones (e.g. `log "d$i"`) are counted but not printed. */
	internal var maxLabels = 300
	fun maxLabels(max: Int) {
		maxLabels = max
	}
}


private var _logIndex = 0
private val _printedPerLabel = mutableMapOf<String, Int>()
private val _hiddenPerLabel = linkedMapOf<String, Int>()
private var _hiddenNewLabels = 0

// labels over the per-label budget are reported one by one; labels over the label budget are lumped together
private fun hide(meta: String, newLabel: Boolean) {
	if (_hiddenPerLabel.isEmpty() && _hiddenNewLabels == 0)
		Runtime.getRuntime().addShutdownHook(Thread {
			val parts = _hiddenPerLabel.entries.sortedByDescending { it.value }.take(10).map { (k, v) -> "\"$k\" x$v" } +
				(if (_hiddenNewLabels > 0) listOf("labels past the first ${LoggerSettings.maxLabels} x$_hiddenNewLabels") else emptyList())
			val total = _hiddenPerLabel.values.sum() + _hiddenNewLabels
			println("--- $total non-answer logs were hidden: ${parts.joinToString(", ")}${if (_hiddenPerLabel.size > 10) ", ..." else ""} ---")
		})
	if (newLabel) {
		if (_hiddenNewLabels++ == 0)
			println("--- more than ${LoggerSettings.maxLabels} log labels (\"$meta\" is the first hidden); hiding new labels (LoggerSettings.maxLabels) ---")
	} else if (_hiddenPerLabel.merge(meta, 1, Int::plus) == 1)
		println("--- log \"$meta\" printed ${LoggerSettings.maxPerLabel} times; hiding the rest (LoggerSettings.maxPerLabel) ---")
}

// The first log of a real run empties the clipboard, so a previous answer can't be pasted while this run is
// still going (2026 d10: part 1's answer was submitted as part 2 while part 2 was still running).
private var _clipboardCleared = false

private fun clearClipboardOnce() {
	if (_clipboardCleared) return
	_clipboardCleared = true
	if (System.getProperty("aoc.input") == null && !InputSettings.usingExample) runCatching { setClipboard("") }
}

fun <T> T.log(meta: String = ""): T {
	clearClipboardOnce()
	val isAnswer = meta == "1" || meta == "2" || meta == "3"
	val printed = _printedPerLabel[meta]
	when {
		isAnswer -> println("%03d %03d:\t$meta\t%s".format(_logIndex / 1000, _logIndex++ % 1000, this))
		!LoggerSettings.logNonAnswers -> _logIndex++
		printed != null && printed >= LoggerSettings.maxPerLabel -> { _logIndex++; hide(meta, newLabel = false) }
		printed == null && _printedPerLabel.size >= LoggerSettings.maxLabels -> { _logIndex++; hide(meta, newLabel = true) }
		else -> {
			_printedPerLabel[meta] = (printed ?: 0) + 1
			println("%03d %03d:\t$meta\t%s".format(_logIndex / 1000, _logIndex++ % 1000, this))
		}
	}
	if (meta == "1" || meta == "2" || meta == "3") {
		val answer = answerString(this)
		recordAnswer(meta, answer)
		// example_runner.py reads this line instead of the toString above, so it compares what would be pasted
		if (System.getProperty("aoc.input") != null) println("@@answer\t$meta\t$answer")
		// an example answer must never end up ready to paste
		if (!InputSettings.usingExample) {
			setClipboard(answer)
			markAnswerLogged()
		}
	}
	return this
}

// what gets pasted into the answer box: the copy string for Loggables (a Point becomes "x,y"), on one line
private fun answerString(data: Any?): String =
	(if (data is Loggable) data.getCopyString() else data.toString()).trim().replace(Regex("\\s+"), " ")

infix fun <T> T.log(meta: Any?): T = this.log(meta.toString())

// tells example_runner.py that part 2 may be unlocked soon, so it starts refetching the puzzle page
private fun markAnswerLogged() {
	val marker = projectRoot()?.resolve("solutions/resources/answer-logged") ?: return
	runCatching { marker.toFile().writeText(System.currentTimeMillis().toString()) }
}

// appends every logged answer to run-history/<date>/answers.tsv, next to the scratch snapshots that today/build.gradle.kts keeps
private fun recordAnswer(part: String, answer: String) {
	val root = projectRoot() ?: return
	runCatching {
		val now = LocalDateTime.now()
		val dir = root.resolve("solutions/resources/run-history/${now.toLocalDate()}").toFile().apply { mkdirs() }
		val file = dir.resolve("answers.tsv")
		if (!file.exists()) file.writeText("time\tpart\tsource\tanswer\n")
		val source = when {
			System.getProperty("aoc.input") != null -> "example_runner"
			InputSettings.usingExample -> "example"
			else -> "real"
		}
		file.appendText("$now\t$part\t$source\t$answer\n")
	}
}

private fun setClipboard(s: String) {
	val selection = StringSelection(s)
	val clipboard: Clipboard = Toolkit.getDefaultToolkit().systemClipboard
	clipboard.setContents(selection, selection)
}