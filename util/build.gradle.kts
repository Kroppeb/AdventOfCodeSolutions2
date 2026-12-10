dependencies {
	api(libs.coroutines)
	api(libs.z3)

	testImplementation(kotlin("test"))

	dependencies {
		testCompileOnly(rootProject.libs.aoc.plugin.annotations)
	}
}




sourceSets {
	val test by getting {
		kotlin.srcDirs("test/")
//		resources.srcDirs("resources/")
	}
}

kotlin {
    explicitApiWarning()	
}