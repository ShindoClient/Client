import org.gradle.kotlin.dsl.invoke

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.forge.gradle)
    alias(libs.plugins.mixin.gradle)
    alias(libs.plugins.shadow)
    kotlin("kapt") version "2.4.10"
}

base {
    archivesName = "ShindoClient"
    version = "6001"
    group = "com.shindoclient"
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

java {
    withSourcesJar()

    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8

    toolchain {
        languageVersion.set(JavaLanguageVersion.of(8))
    }
}

kotlin {
    compilerOptions {
        jvmToolchain(8)
        freeCompilerArgs.add("-Xallow-no-source-files")
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}

minecraft {
    version = "1.8.9"
    runDir = "run"
    mappings = "stable_22"
    makeObfSourceJar = false
    setTweakClass("com.shindoclient.injection.mixin.ShindoTweaker")
    setMainClass("net.minecraft.launchwrapper.Launch")
}

repositories {
    mavenLocal {
        content { includeModule("com.github.ShindoClient", "addon-api") }
    }
    mavenCentral()
    maven("https://jitpack.io")
    maven("https://repo.spongepowered.org/maven/")
    maven("https://maven.cleanroommc.com")
}

val embed = configurations.create("embed")

val compile = configurations.create("compile") {
	extendsFrom(embed)
}

configurations.named("implementation") {
	extendsFrom(compile)
}

dependencies {
    embed(kotlin("stdlib"))
    "annotationProcessor"(libs.mixin)
    embed(libs.mixin) {
        exclude(module = "launchwrapper")
        exclude(module = "guava")
        exclude(module = "gson")
        exclude(module = "commons-io")
    }

	embed(project(path = ":lwjgl3-compat", configuration = "lwjgl3ShadowElements"))

    // Hardware info
    embed(libs.oshi.core) {
        exclude(module = "slf4j-api")
    }

	embed(libs.discordipc)
	embed(libs.shindo.addon.api)
}

mixin {
    defaultObfuscationEnv = "searge"
    add("main", "mixins.shindo.refmap.json")
}

tasks.processResources {
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
    inputs.property("version", project.version)
    inputs.files("src/main/resources")
    outputs.dir("build/classes/main")
    copy {
        from("src/main/resources")
        into("build/classes/main")
    }
}
tasks.shadowJar {
    dependsOn(embed)

	mergeServiceFiles()

    relocate("oshi", "com.shindoclient.libs.oshi")
	relocate("discordipc", "com.shindoclient.libs.discordipc")
    archiveClassifier.set("")

	exclude("META-INF/versions/**")
	exclude("/**/module-info.class")

	manifest {
        attributes(
            "MixinConfigs" to "mixins.shindo.json",
            "TweakClass" to "com.shindoclient.injection.mixin.ShindoTweaker",
            "TweakOrder" to 0,
            "Manifest-Version" to "1.0",
            "FMLAT" to "shindo_at.cfg",
        )
    }
}

tasks.build {
    dependsOn(tasks.shadowJar)
}