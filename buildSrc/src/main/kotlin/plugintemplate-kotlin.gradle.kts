plugins {
    // `kotlin("jvm")` is applied before the Java convention on purpose: `java.withSourcesJar()`
    // must be configured after the Kotlin plugin. When the `java` plugin is configured first, the
    // sources JAR is built from `main/re/...` instead of `re/...`, every file shows up twice in the
    // `sourcesElements` variant and the resources are dropped.
    kotlin("jvm")
    id("plugintemplate-java")
}

// Production Kotlin needs the stdlib at runtime, so it is declared as `implementation` and ends up
// as a runtime dependency in the POM. For the plugin itself that also means the stdlib is embedded
// in the shaded JAR, which Paper requires; `plugintemplate-plugin` therefore rejects the opt-out
// below for the deployed plugin. Library modules whose runtime already provides the stdlib (a
// Fabric/NeoForge loader, a plugin embedding it, ...) can opt out with
// `-Pplugintemplate.kotlin.stdlib=provided`, which keeps the stdlib off the published classpath and
// out of the POM. Using that flag for a standalone module makes the consumer fail with
// `NoClassDefFoundError: kotlin/jvm/internal/Intrinsics` unless it provides the stdlib itself.
// The property is build-wide: Gradle only reads the root `gradle.properties` (and the one in
// `GRADLE_USER_HOME`), so a `gradle.properties` placed in a module is ignored and no per-module
// switch exists.
val stdlibProvided = providers.gradleProperty(KOTLIN_STDLIB_PROPERTY).orNull == "provided"

dependencies {
    if (stdlibProvided) {
        compileOnly(kotlin("stdlib"))
        testImplementation(kotlin("stdlib"))
    } else {
        implementation(kotlin("stdlib"))
    }

    testImplementation(kotlin("test"))
}
