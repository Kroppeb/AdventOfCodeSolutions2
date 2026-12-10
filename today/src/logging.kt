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
}


private var _logIndex = 0
fun <T> T.log(meta: String = ""): T {
	if (!LoggerSettings.logNonAnswers && !(meta == "1" || meta == "2" || meta == "3"))
		_logIndex++
	else
		println("%03d %03d:\t$meta\t%s".format(_logIndex / 1000, _logIndex++ % 1000, this))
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