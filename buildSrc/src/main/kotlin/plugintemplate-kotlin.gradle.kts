plugins {
    // `kotlin("jvm")` is applied before the Java convention on purpose: `java.withSourcesJar()`
    // must be configured after the Kotlin plugin. When the `java` plugin is configured first, the
    // sources JAR is built from `main/re/...` instead of `re/...`, every file shows up twice in the
    // `sourcesElements` variant and the resources are dropped.
    kotlin("jvm")
    id("plugintemplate-java")
}

dependencies {
    // Production Kotlin: consumers need the stdlib at runtime, so it is declared instead of being
    // a hidden requirement. For the plugin itself it also means the stdlib lands inside the shaded
    // JAR, which is required because Paper provides none. The Kotlin plugin does not add it on its
    // own because `kotlin.stdlib.default.dependency=false`.
    implementation(kotlin("stdlib"))

    testImplementation(kotlin("test"))
}
