import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
	alias(libs.plugins.kotlin.jvm)
	alias(libs.plugins.shadow)
}

apply(from = rootProject.file("gradle/lwjgl3-compat/modules.gradle.kts"))

val lwjgl3Version = extra["lwjgl3Version"] as String
val lwjgl3Modules = extra["lwjgl3Modules"] as List<String>
val lwjgl3NativeModules = extra["lwjgl3NativeModules"] as List<String>
val lwjgl3NativeClassifiers = extra["lwjgl3NativeClassifiers"] as List<String>

repositories {
	mavenCentral()
}

val lwjgl3Bundle by configurations.creating

val lwjgl3ShadowElements = configurations.create("lwjgl3ShadowElements") {
	isCanBeConsumed = true
	isCanBeResolved = false
}

artifacts {
	add(lwjgl3ShadowElements.name, tasks.named<ShadowJar>("shadowJar"))
}

dependencies {
	lwjgl3Bundle("org.lwjgl:lwjgl:$lwjgl3Version")

	lwjgl3Modules.forEach { module ->
		lwjgl3Bundle("org.lwjgl:lwjgl-$module:$lwjgl3Version")
	}

	lwjgl3NativeClassifiers.forEach { classifier ->
		lwjgl3Bundle("org.lwjgl:lwjgl:$lwjgl3Version:$classifier")
	}

	lwjgl3NativeModules.forEach { module ->
		lwjgl3NativeClassifiers.forEach { classifier ->
			lwjgl3Bundle("org.lwjgl:lwjgl-$module:$lwjgl3Version:$classifier")
		}
	}
}

tasks.named<ShadowJar>("shadowJar") {
	configurations = listOf(lwjgl3Bundle)

	archiveBaseName.set("lwjgl3-compat")
	archiveClassifier.set("")

	relocate("org.lwjgl.BufferUtils", "org.lwjgl3.BufferUtils")
	relocate("org.lwjgl.PointerBuffer", "org.lwjgl3.PointerBuffer")

	exclude("META-INF/versions/**")
}

tasks.named<Jar>("jar") {
	archiveClassifier.set("plain")
}
