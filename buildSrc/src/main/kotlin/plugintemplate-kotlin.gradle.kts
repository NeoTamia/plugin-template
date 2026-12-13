plugins {
    // `kotlin("jvm")` is applied before the Java convention on purpose: `java.withSourcesJar()`
    // must be configured after the Kotlin plugin. When the `java` plugin is configured first, the
    // sources JAR is built from `main/re/...` instead of `re/...`, every file shows up twice in the
    // `sourcesElements` variant and the resources are dropped.
    kotlin("jvm")
    id("plugintemplate-java")
}

<<<<<<< dest
// Production Kotlin needs the stdlib at runtime, so it is declared as `implementation` and ends up
// as a runtime dependency in the POM. Every module of this template ends up inside the plugin JAR,
// and nothing on Paper provides the Kotlin runtime, so the stdlib is always shipped: there is no
// `-provided` variant to apply here. `checkShadedPluginJar` requires `kotlin/Unit.class` in the
// shaded JAR to prove it really is.
=======
// The stdlib is an `implementation` dependency, so it reaches the POM as a runtime dependency: this
// convention is meant for applications and for JVM libraries that ship their runtime, which is the
// common case and what the metadata has to say.
//
// A module whose consumers already provide the stdlib applies `plugintemplate-kotlin-provided` instead of
// this plugin: same Kotlin support, but the stdlib stays `compileOnly`.
>>>>>>> template
dependencies {
    implementation(kotlin("stdlib"))

    testImplementation(kotlin("test"))
}
