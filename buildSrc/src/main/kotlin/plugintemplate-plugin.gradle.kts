import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("plugintemplate-java")
    id("com.gradleup.shadow")
}

// A Paper plugin is deployed as a single JAR, so Shadow belongs here and only here: the shaded JAR
// *is* the artifact that ends up in `plugins/`. Library modules use `plugintemplate-java` /
// `plugintemplate-kotlin` and are published unshaded.
tasks.withType<ShadowJar> {
    archiveClassifier.set("")

    // `ntconfig` finds its format implementations through `ServiceLoader`, so the service files
    // have to be merged and rewritten when the packages below are relocated.
    mergeServiceFiles()

    // Everything embedded is relocated into the plugin's own namespace so two plugins shipping
    // different versions of the same library cannot collide. Not relocated on purpose:
    //  - the Paper API: it is `compileOnly`, provided by the server;
    //  - the Kotlin stdlib: Bukkit gives every plugin its own class loader, so an unrelocated copy
    //    cannot clash with another plugin, while relocating `kotlin.*` breaks `@Metadata` and the
    //    reflection used by compiler-generated code.
    // Shadow's auto relocation cannot express that exclusion (it relocates every package it finds,
    // `kotlin/` included), so the list stays explicit and `checkShadedPluginJar` below makes the
    // build fail when a new dependency is embedded without an entry here.
    relocate("re.neotamia.config", "re.neotamia.plugintemplate.libs.ntconfig")
    relocate("re.neotamia.nightconfig", "re.neotamia.plugintemplate.libs.nightconfig")
    relocate("org.snakeyaml", "re.neotamia.plugintemplate.libs.snakeyaml")

    // Annotations are compile-time only (CLASS retention), so they are dropped instead of being
    // relocated: they would otherwise add two more packages that nothing reads at runtime.
    exclude("org/jetbrains/annotations/**")
    exclude("org/intellij/lang/annotations/**")
}

// The thin JAR is only kept around for debugging; the shaded one takes the plain name.
tasks.named<Jar>("jar") {
    archiveClassifier.set("stripped")
}

// Official replacement for skipping the `shadowRuntimeElements` variant when publishing: a
// deployable plugin is not a library, so consumers must not resolve the bundled dependencies under
// the plugin's coordinates.
shadow {
    addShadowVariantIntoJavaComponent.set(false)
}

// `build/repo` is uploaded by the CI as the plugin download, so it must contain the shaded JAR and
// not the thin one. This task only exists for the plugin project: the library modules of this
// template are not deployed on their own.
val copyJars = tasks.register<Copy>("copyJars") {
    group = "publishing"
    description = "Copies the deployable plugin JAR to a local directory."
    from(tasks.shadowJar)
    enabled = false
}

project.afterEvaluate {
    if (project.extra.has("localJarRepo")) {
        copyJars.configure {
            into(rootProject.layout.buildDirectory.dir("repo"))
            enabled = true
        }
    }
}

// Guards the two failure modes that only show up on a server: a missing descriptor and a
// dependency embedded without relocation. Wired into `check`, so `build` covers it.
val checkShadedPluginJar = tasks.register<CheckShadedPluginJarTask>("checkShadedPluginJar") {
    jarFile.set(tasks.shadowJar.flatMap { it.archiveFile })
    requiredEntries.set(listOf("plugin.yml"))
    allowedEntryPatterns.set(
        listOf(
            // The plugin and everything relocated into it.
            "re/neotamia/plugintemplate/**",
            // Embedded as-is: provided by nobody on Paper, harmless thanks to Bukkit's per-plugin
            // class loader.
            "kotlin/**",
            "kotlinx/**",
            // Build metadata (manifest, Kotlin module files, service files, ...).
            "META-INF/**",
            "plugin.yml",
            "paper-plugin.yml",
            // Placeholder coming from `src/main/resources/.gitkeep`.
            ".gitkeep"
        )
    )
}

tasks.named("check") {
    dependsOn(checkShadedPluginJar)
}

tasks.build {
    dependsOn(tasks.shadowJar)
    finalizedBy(copyJars)
}
