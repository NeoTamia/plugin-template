import com.diffplug.spotless.LineEnding
import org.gradle.api.tasks.testing.logging.TestLogEvent
import org.gradle.internal.extensions.stdlib.capitalized

plugins {
    // `kotlin("jvm")` must be applied before `java-library` (and therefore before
    // `java.withSourcesJar()`): when the `java` plugin is configured first, the sources JAR
    // is built from `main/re/...` instead of `re/...`, every file shows up twice in the
    // `sourcesElements` variant and the resources are dropped.
    kotlin("jvm")
    idea
    jacoco
    `maven-publish`
    // Library modules of this template are published as plain libraries: no shaded / fat JAR
    // and no `shadowRuntimeElements` variant. Only the plugin itself is shaded, see
    // `plugintemplate-plugin.gradle.kts`.
    `java-library`
    id("com.diffplug.spotless")
}

val baseGroup = "re.neotamia.plugintemplate"
group = when {
    project.path.startsWith(":modules:core") -> "$baseGroup.core"
    else -> baseGroup
}
version = findProperty("version")!!

// The root project is the plugin, `:modules` is the aggregator holding the plugin code and
// `:modules:core` is the actual implementation. The aggregator must not reuse the plugin's
// coordinates, otherwise both projects publish `re.neotamia.plugintemplate:plugin-template`
// and silently overwrite each other.
val moduleName = project.path.removePrefix(":modules").replace(":", "-")
val baseName = when {
    moduleName == "-" -> "PluginTemplate"
    moduleName.isEmpty() -> "PluginTemplate-${project.name}"
    else -> "PluginTemplate$moduleName"
}
base {
    archivesName.set(baseName)
}

repositories {
    mavenCentral()
    mavenLocal()
    maven {
        name = "jitpack"
        url = uri("https://jitpack.io")
    }
    maven {
        name = "neotamiaReleases"
        url = uri("https://repo.neotamia.re/releases")
    }
    maven {
        name = "neotamiaSnapshots"
        url = uri("https://repo.neotamia.re/snapshots")
    }
    maven {
        name = "neotamiaPrivate"
        url = uri("https://repo.neotamia.re/private")
    }
    maven {
        name = "papermc-repo"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
}

// `kotlin.stdlib.default.dependency=false` (see gradle.properties) keeps the Kotlin plugin from
// adding the stdlib everywhere. A module that ships Kotlin in `main` must declare the stdlib as
// an `implementation` dependency so it is published in the POM / module metadata as a runtime
// dependency; a Java-only module, or a module with Kotlin in tests only, must not expose it on
// the `main` classpath.
val hasKotlinMainSources = listOf("src/main/kotlin", "src/main/java").any { sourceRoot ->
    layout.projectDirectory
        .dir(sourceRoot)
        .asFileTree
        .matching { include("**/*.kt") }
        .files
        .isNotEmpty()
}

dependencies {
    val libs = project.extensions.getByType<VersionCatalogsExtension>().named("libs")

    if (hasKotlinMainSources) {
        implementation(kotlin("stdlib"))
    }
    // Provided by the server at runtime, never bundled and never relocated.
    compileOnly(libs.findLibrary("papermcApi").get())

    testImplementation(kotlin("test"))
}

java {
    withSourcesJar()
    withJavadocJar()
}

kotlin {
    jvmToolchain(21)
}

spotless {
    isEnforceCheck = findProperty("spotless.enforceCheck")?.toString()?.toBoolean() ?: true
    lineEndings = LineEnding.UNIX

    java {
        toggleOffOn()
        targetExclude("**/src/test/**")

        removeUnusedImports()
        // Cleanthat will refactor your code, but it may break your style: apply it before your formatter
        cleanthat()
        formatAnnotations()
    }

    kotlin {
        toggleOffOn()
        targetExclude("**/src/test/**")

        ktlint()
    }

    kotlinGradle {
        toggleOffOn()
        target("*.gradle.kts")
        ktlint()
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()

    testLogging {
        events(
            TestLogEvent.FAILED,
            TestLogEvent.PASSED,
            TestLogEvent.SKIPPED
        )
    }
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}

project.afterEvaluate {
    if (project.extra.has("publish")) {
        publishing {
            repositories {
                mavenLocal()
                maven {
                    var repository = System.getProperty("repository.name", "snapshots")
                    name = "neotamia${repository.capitalized()}"
                    url = uri("https://repo.neotamia.re/${repository}")
                    credentials(PasswordCredentials::class) {
                        username = (findProperty("${name}Username") ?: System.getenv("MAVEN_USERNAME")) as String?
                        password = (findProperty("${name}Password") ?: System.getenv("MAVEN_PASSWORD")) as String?
                    }
                }
            }
        }

        publishing {
            publications {
                create<MavenPublication>("mavenJava") {
                    val kebabName = baseName.replace(Regex("(?<=[a-z])(?=[A-Z])"), "-").lowercase()
                    artifactId = kebabName
                    pom {
                        name = "PluginTemplate ${project.name}"
                        description = "plugin-template, ${project.name} module."
                        url = "https://github.com/NeoTamia/plugin-template"
                        developers {
                            developer {
                                id = "NeoTamia"
                                url = "https://github.com/NeoTamia"
                            }
                        }
                        scm {
                            connection = "scm:git:https://github.com/NeoTamia/plugin-template.git"
                            developerConnection = "scm:git:ssh://git@github.com:NeoTamia/plugin-template.git"
                            url = "https://github.com/NeoTamia/plugin-template"
                        }
                    }
                    // javadoc & sources jars already added with `components["java"]`
                    from(components["java"])
                }
            }
        }
    }
}
