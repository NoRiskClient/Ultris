pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.minecraftforge.net/")
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "ultris"

include("core", "bukkit", "velocity", "bungeecord", "example")

listOf("fabric-1.20.1", "fabric-1.20.5", "neoforge-1.21.1", "neoforge-1.21.11", "forge-1.20.1", "forge-1.21.10").forEach { name ->
    include(name)
    project(":$name").projectDir = file(name.replaceFirst("-", "/"))
}
