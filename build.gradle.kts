plugins {
    `java-library`
    `maven-publish`
    alias(libs.plugins.shadow) apply false
    alias(libs.plugins.loom) apply false
    alias(libs.plugins.moddev) apply false
    alias(libs.plugins.forgegradle) apply false
}

val modLoaders = setOf("fabric", "forge", "neoforge")
val lombok = libs.lombok
val log4jApi = libs.log4j.api
val log4jCore = libs.log4j.core
val ultrisVersion = libs.versions.ultris.get()

allprojects {
    group = "gg.norisk"
    version = ultrisVersion
}

tasks.jar { enabled = false }

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "maven-publish")

    dependencies {
        compileOnly(lombok)
        annotationProcessor(lombok)
        testCompileOnly(lombok)
        testAnnotationProcessor(lombok)
        api(log4jApi)
        runtimeOnly(log4jCore)
    }

    repositories {
        mavenCentral {
            content {
                excludeGroupByRegex("net\\.fabricmc(\\..*)?")
                excludeGroupByRegex("net\\.neoforged(\\..*)?")
                excludeGroupByRegex("net\\.minecraftforge(\\..*)?")
                excludeGroupByRegex("com\\.mojang(\\..*)?")
                excludeGroupByRegex("io\\.papermc(\\..*)?")
                excludeGroup("com.velocitypowered")
                excludeGroup("net.md-5")
            }
        }
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://central.sonatype.com/repository/maven-snapshots/") {
            mavenContent { snapshotsOnly() }
        }
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.minecraftforge.net/")
    }

    java {
        toolchain.languageVersion = JavaLanguageVersion.of(21)
        withSourcesJar()
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release = if (project.name in modLoaders) 21 else 17
    }

    base.archivesName = "${rootProject.name}-${project.name}"

    tasks.withType<ProcessResources>().configureEach {
        val props = mapOf("version" to project.version.toString())
        inputs.properties(props)
        filesMatching(listOf("*.yml", "*.json", "META-INF/*.toml")) { expand(props) }
    }

    publishing {
        publications.create<MavenPublication>("maven") {
            artifactId = "${rootProject.name}-${project.name}"
            from(components["java"])
            pom {
                name = "${rootProject.name}-${project.name}"
                description = "Loader- and version-independent server API for the NoRisk Client"
                url = "https://github.com/NoRiskClient/Ultris"
                developers {
                    listOf("S42yt", "MrKavatch", "NoRiskClient").forEach { dev -> developer { id = dev; name = dev } }
                }
            }
        }
        repositories {
            listOf("production" to "norisk-production", "dev" to "maven-releases").forEach { (repoName, path) ->
                maven {
                    name = repoName
                    url = uri("https://maven.norisk.gg/repository/$path/")
                    credentials {
                        username = System.getenv("NORISK_NEXUS_USERNAME") ?: project.findProperty("noriskMavenUsername")?.toString()
                        password = System.getenv("NORISK_NEXUS_PASSWORD") ?: project.findProperty("noriskMavenPassword")?.toString()
                    }
                }
            }
        }
    }
}
