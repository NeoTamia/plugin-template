import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("plugintemplate-java")
    id("com.gradleup.shadow")
}

// A Paper plugin ships its own Kotlin runtime: no server provides `kotlin/`, so the shaded JAR
// must embed it. `-Pplugintemplate.kotlin.stdlib=provided` would produce a plugin that deploys
// fine and then dies with `NoClassDefFoundError` on the first Kotlin class it touches, so the
// build refuses that value instead of shipping a JAR that cannot load. The property is
// build-wide (Gradle only reads the root `gradle.properties`), so checking it here covers the
// whole build.
if (providers.gradleProperty(KOTLIN_STDLIB_PROPERTY).orNull == "provided") {
    throw GradleException(
        "-P$KOTLIN_STDLIB_PROPERTY=provided is not supported by this template: a Paper plugin "
            + "must embed the Kotlin stdlib, because nothing on the server provides it, and a "
            + "plugin without it dies with NoClassDefFoundError on the first Kotlin class it "
            + "touches. Remove the property, or write the plugin in pure Java with "
            + "`plugintemplate-java` only."
    )
}

// A Paper plugin is deployed as a single JAR, so Shadow belongs here and only here: the shaded JAR
// *is* the artifact that ends up in `plugins/`. Library modules use `plugintemplate-java` /
// `plugintemplate-kotlin` and are published unshaded.
tasks.withType<ShadowJar> {
    archiveClassifier.set("")

    // `ntconfig` finds its format implementations through `ServiceLoader`, so the service files
    // have to be merged and rewritten when the packages below are relocated.
    mergeServiceFiles()

    // Everything embedded is relocated into the plugin's own namespace. This is mandatory, not
    // cosmetic: with a Bukkit `plugin.yml` load the server resolves plugin classes through a shared
    // lookup, so two plugins embedding different versions of one library collide. Not relocated on
    // purpose:
    //  - the Paper API: it is `compileOnly`, provided by the server;
    //  - the Kotlin stdlib: nothing on Paper provides it, so it is embedded, and relocating
    //    `kotlin.*` breaks `@Metadata` and the reflection used by compiler-generated code. Only a
    //    `paper-plugin.yml` load (isolated class loader per plugin) would make an unrelocated copy
    //    safe.
    // Shadow's auto relocation cannot express that exclusion (it relocates every package it finds,
    // `kotlin/` included), so the list stays explicit and `checkShadedPluginJar` below makes the
    // build fail when a new dependency is embedded without an entry here.
    // Targets are derived from `TEMPLATE_GROUP` (the plugin's own package), which is exactly the
    // one string the project-setup workflow renames: a generated project relocates into its own
    // namespace without touching this list. The sources are dependency packages and must never be
    // renamed by the setup.
    relocate("re.neotamia.config", "$TEMPLATE_GROUP.libs.ntconfig")
    relocate("re.neotamia.nightconfig", "$TEMPLATE_GROUP.libs.nightconfig")
    relocate("org.snakeyaml", "$TEMPLATE_GROUP.libs.snakeyaml")

    // Annotations are compile-time only (CLASS retention), so they are dropped instead of being
    // relocated: they would otherwise add two more packages that nothing reads at runtime.
    exclude("org/jetbrains/annotations/**")
    exclude("org/intellij/lang/annotations/**")
    // Build metadata of the embedded jars: noise in a plugin, and it would widen the allow-list.
    exclude("META-INF/maven/**")
    exclude(".gitkeep")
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
    // The descriptor, the `paper-plugin.yml` variant, and proof that the Kotlin runtime is
    // embedded: without it the plugin loads and then fails on its first Kotlin class.
    requiredEntries.set(listOf("plugin.yml", "paper-plugin.yml", "kotlin/Unit.class"))
    allowedEntryPatterns.set(
        listOf(
            // The plugin and everything relocated into it. Derived from the template package, which
            // is the string the project-setup workflow renames, so a generated project keeps
            // matching its own classes.
            "${TEMPLATE_GROUP.replace('.', '/')}/**",
            // Embedded as-is: nothing on Paper provides it, and it must stay usable as `kotlin.*`.
            "kotlin/**",
            // Build metadata, restricted to what is actually expected.
            "META-INF/MANIFEST.MF",
            "META-INF/services/**",
            "META-INF/*.kotlin_module",
            "META-INF/LICENSE*",
            "META-INF/NOTICE*",
            "plugin.yml",
            "paper-plugin.yml"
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
