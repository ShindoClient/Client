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
    mavenCentral()
    maven("https://jitpack.io")
    maven("https://repo.spongepowered.org/maven/")
    maven("https://maven.cleanroommc.com")
}

val embed: Configuration by configurations.creating
configurations {
    val compile by creating {
        extendsFrom(embed)
    }
    getByName("implementation").extendsFrom(compile)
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

    embed(files("libs/lwjgl-soar.jar"))
    embed(files("libs/lwjgl-tinyfd.jar"))
    embed(files("libs/lwjgl-soar-natives.jar"))

    // Hardware info
    embed("com.github.oshi:oshi-core:6.9.0") {
        exclude(module = "slf4j-api")
    }

    embed(files("libs/lwjgl-shindo.jar"))
    embed(files("libs/lwjgl-shindo-natives.jar"))
    testImplementation(kotlin("test"))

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
    relocate("oshi", "com.shindoclient.libs.oshi")
    archiveClassifier.set("")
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

reobf {
    tasks.shadowJar {}
}

tasks.build {
    dependsOn(tasks.shadowJar)
}