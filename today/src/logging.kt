import me.kroppeb.aoc.helpers.InputSettings
import me.kroppeb.aoc.helpers.Loggable
import me.kroppeb.aoc.helpers.projectRoot
import java.awt.Toolkit
import java.awt.datatransfer.Clipboard
import java.awt.datatransfer.StringSelection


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
	// an example answer must never end up ready to paste
	if ((meta == "1" || meta == "2" || meta == "3") && !InputSettings.usingExample) {
		setClipboard(this)
		markAnswerLogged()
	}
	return this
}

infix fun <T> T.log(meta: Any?): T = this.log(meta.toString())

// tells example_runner.py that part 2 may be unlocked soon, so it starts refetching the puzzle page
private fun markAnswerLogged() {
	val marker = projectRoot()?.resolve("solutions/resources/answer-logged") ?: return
	runCatching { marker.toFile().writeText(System.currentTimeMillis().toString()) }
}

private fun setClipboard(data: Any?) {
	val s: String = if (data is Loggable) data.getCopyString() else data.toString()
	val selection = StringSelection(s)
	val clipboard: Clipboard = Toolkit.getDefaultToolkit().systemClipboard
	clipboard.setContents(selection, selection)
}