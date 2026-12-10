plugins {
    alias(libs.plugins.shadow)
}

dependencies {
    api(project(":core"))
    compileOnly(libs.bungeecord)
    testImplementation(libs.bungeecord)
    testImplementation(libs.junit)
    testRuntimeOnly(libs.junit.launcher)
}

tasks.shadowJar {
    archiveClassifier = ""
    relocate("com.fasterxml.jackson", "gg.norisk.ultris.libs.jackson")
    relocate("org.msgpack", "gg.norisk.ultris.libs.msgpack")
}

tasks.jar { archiveClassifier = "thin" }

tasks.test {
    useJUnitPlatform()
}

tasks.assemble { dependsOn(tasks.shadowJar) }
