package me.kroppeb.aoc.helpers

import java.nio.file.Path
import kotlin.io.path.exists

/** The repository root, found by walking up from the working directory. */
public fun projectRoot(): Path? =
	generateSequence(Path.of(System.getProperty("user.dir")).toAbsolutePath()) { it.parent }
		.firstOrNull { it.resolve("settings.gradle.kts").exists() }
