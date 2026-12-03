@file:Suppress("UnstableApiUsage")

plugins {
	alias(libs.plugins.kotlin)
}

subprojects {
	apply(plugin = rootProject.libs.plugins.kotlin.get().pluginId)
}

allprojects {
	repositories {
		mavenCentral()
	}

	// example_runner.py builds alongside the IDE; sharing build/ would make both compile into the same incremental caches
	providers.gradleProperty("aoc.buildDir").orNull?.let { layout.buildDirectory = layout.projectDirectory.dir(it) }


	val compilerPlugin by configurations.registering

	dependencies {
		compileOnly(rootProject.libs.aoc.plugin.annotations)
		compilerPlugin(rootProject.libs.aoc.plugin)
	}


	sourceSets {
		val main by getting {
			kotlin.srcDirs("src/")
			resources.srcDirs("resources/")
		}
	}

	kotlin {
		jvmToolchain(21)
		compilerOptions {
			for (plugin in compilerPlugin.get()) {
				freeCompilerArgs.add("-Xplugin=${plugin.absolutePath}")
			}
			freeCompilerArgs.add("-Xcontext-receivers")
		}
	}

	// Used by example_runner.py to launch the compiled solution without going through Gradle for every example.
	tasks.register("printLaunchInfo") {
		val classpath = sourceSets.main.get().runtimeClasspath
		val launcher = javaToolchains.launcherFor(java.toolchain)
		dependsOn(tasks.classes)
		doLast {
			println(launcher.get().executablePath.asFile.absolutePath)
			println(classpath.asPath)
		}
	}
}
