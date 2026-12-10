plugins {
    alias(libs.plugins.forgegradle)
    alias(libs.plugins.shadow)
}

val shade = configurations.create("shade")

sourceSets.main { java.srcDir("../common/src/main/java") }

repositories {
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    minecraft.mavenizer(this)
}

minecraft {
    mappings("official", libs.versions.forge.mc12110.get().substringBefore("-"))
}

dependencies {
    implementation(minecraft.dependency(libs.forge.mc12110.get().toString()))
    api(project(":core"))
    shade(project(":core"))
}

tasks.shadowJar {
    archiveClassifier = ""
    configurations = listOf(shade)
    relocate("com.fasterxml.jackson", "gg.norisk.ultris.libs.jackson")
    relocate("org.msgpack", "gg.norisk.ultris.libs.msgpack")
}

tasks.jar { archiveClassifier = "thin" }

tasks.assemble { dependsOn(tasks.shadowJar) }
