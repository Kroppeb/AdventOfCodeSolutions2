import java.security.MessageDigest
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

dependencies {
	implementation(projects.util)
}

// Keeps a timestamped copy of the scratch file every time it gets built (IDE runs and example_runner.py rebuilds),
// so a solve can be replayed and analysed afterwards. Lands in solutions/resources/run-history/<date>/, which is gitignored.
val snapshotScratch by tasks.registering {
	val scratch = layout.projectDirectory.file("src/day xx.kt").asFile
	val historyRoot = rootProject.layout.projectDirectory.dir("solutions/resources/run-history").asFile
	val builder = if (providers.gradleProperty("aoc.buildDir").isPresent) "example_runner" else "ide"
	outputs.upToDateWhen { false }
	doLast {
		if (!scratch.exists()) return@doLast
		val now = LocalDateTime.now()
		val dir = historyRoot.resolve(now.format(DateTimeFormatter.ISO_LOCAL_DATE)).apply { mkdirs() }
		val bytes = scratch.readBytes()
		val hash = MessageDigest.getInstance("SHA-1").digest(bytes).joinToString("") { "%02x".format(it) }.take(12)
		// identical content is stored once; the log still records every build
		val snapshot = dir.resolve("$hash.kt")
		if (!snapshot.exists()) snapshot.writeBytes(bytes)
		val log = dir.resolve("builds.tsv")
		if (!log.exists()) log.writeText("time\tbuilder\tsnapshot\tlines\n")
		log.appendText("${now}\t$builder\t${snapshot.name}\t${bytes.count { it == '\n'.code.toByte() }}\n")
	}
}

tasks.compileKotlin { dependsOn(snapshotScratch) }
