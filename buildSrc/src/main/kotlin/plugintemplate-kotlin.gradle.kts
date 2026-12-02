plugins {
    // `kotlin("jvm")` is applied before the Java convention on purpose: `java.withSourcesJar()`
    // must be configured after the Kotlin plugin. When the `java` plugin is configured first, the
    // sources JAR is built from `main/re/...` instead of `re/...`, every file shows up twice in the
    // `sourcesElements` variant and the resources are dropped.
    kotlin("jvm")
    id("plugintemplate-java")
}

// Production Kotlin needs the stdlib at runtime, so it is declared as `implementation` and ends up
// as a runtime dependency in the POM. Every module of this template ends up inside the plugin JAR,
// and nothing on Paper provides the Kotlin runtime, so the stdlib is always shipped: there is no
// `-provided` variant to apply here. `checkShadedPluginJar` requires `kotlin/Unit.class` in the
// shaded JAR to prove it really is.
dependencies {
    implementation(kotlin("stdlib"))

    testImplementation(kotlin("test"))
}
