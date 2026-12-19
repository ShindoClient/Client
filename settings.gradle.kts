buildscript {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.minecraftforge.net")
        maven("https://repo.spongepowered.org/maven")
        maven("https://jitpack.io")
    }

    dependencies {
        classpath("com.ShindoClient:ForgeGradle:e454c9b")
        classpath("com.ShindoClient:MixinGradle:bca7c65")
    }
}
rootProject.name = "Client"

include("lwjgl3-compat")

