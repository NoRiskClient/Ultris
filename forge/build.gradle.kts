plugins {
    alias(libs.plugins.forgegradle)
    alias(libs.plugins.shadow)
}

val shade: Configuration by configurations.creating

repositories {
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    minecraft.mavenizer(this)
}

minecraft {
    mappings("official", libs.versions.forge.get().substringBefore("-"))
}

dependencies {
    implementation(minecraft.dependency(libs.forge.get().toString()))
    api(project(":core"))
    shade(project(":core"))
}

tasks.shadowJar {
    archiveClassifier = ""
    configurations = listOf(shade)
    relocate("com.fasterxml.jackson", "gg.norisk.serverapi.libs.jackson")
    relocate("org.msgpack", "gg.norisk.serverapi.libs.msgpack")
}

tasks.jar { archiveClassifier = "thin" }

tasks.assemble { dependsOn(tasks.shadowJar) }
