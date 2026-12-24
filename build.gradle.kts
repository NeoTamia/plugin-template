<<<<<<< dest
import xyz.jpenilla.resourcefactory.bukkit.BukkitPluginYaml

plugins {
    `plugintemplate-plugin`
    alias(libs.plugins.paperweight) apply false
    alias(libs.plugins.runPaper)
    alias(libs.plugins.resourceFactoryBukkit) // For plugin.yml generation
    alias(libs.plugins.resourceFactoryPaper) // For paper-plugin.yml generation
}

extra["localJarRepo"] = true

// Publishing is opt-in: a module becomes publishable by applying `plugintemplate-publish`. The
// plugin project and the `:modules` aggregator never do: their JARs are release artifacts, not Maven
// artifacts. With no opt-in there is no `publish` task to run, so Gradle fails on its own with
// "Task 'publish' not found"; this guard is not what makes the build fail, it is what makes it fail
// legibly, explaining the convention instead of leaving a missing-task error in the CI log.
//
// This only triggers on publish tasks, so `./gradlew build` is never affected.

val publishPluginId = "plugintemplate-publish"

gradle.projectsEvaluated {
    val requested = gradle.startParameter.taskNames
        .filter { it.substringAfterLast(':').startsWith("publish") }
    if (requested.isEmpty() || subprojects.any { it.plugins.hasPlugin(publishPluginId) }) {
        return@projectsEvaluated
    }

    throw GradleException(
        buildString {
            appendLine("Cannot run ${requested.joinToString(", ")}: no module applies the `$publishPluginId` plugin.")
            appendLine()
            appendLine("Publishing is opt-in so that modules which are not meant to be distributed never publish")
            appendLine("by accident. To make a module publishable, apply the plugin next to its language convention:")
            appendLine()
            appendLine("    plugins {")
            appendLine("        id(\"plugintemplate-kotlin\")   // or id(\"plugintemplate-java\")")
            appendLine("        id(\"$publishPluginId\")")
            appendLine("    }")
            appendLine()
            appendLine("Then run `./gradlew publish -Drepository.name=snapshots`. The plugin JAR itself is a release")
            appendLine("artifact (build/repo) and must not be published.")
        }
    )
}

dependencies {
    implementation(projects.modules)
}

tasks {
    runServer {
        minecraftVersion("1.21.11")
        downloadPlugins {
            github("milkbowl", "Vault", "1.7.3", "Vault.jar")
            url("https://download.luckperms.net/1612/bukkit/loader/LuckPerms-Bukkit-5.5.24.jar")
        }
        args("--port", "25566")
        jvmArgs("-Dcom.mojang.eula.agree=true")
    }
}

tasks.jar {
    manifest.attributes(
        "paperweight-mappings-namespace" to "mojang"
    )
}

tasks.withType(xyz.jpenilla.runtask.task.AbstractRun::class) {
    javaLauncher = javaToolchains.launcherFor {
        vendor = JvmVendorSpec.JETBRAINS
        languageVersion = JavaLanguageVersion.of(21)
    }
    jvmArgs("-XX:+AllowEnhancedClassRedefinition")
}

paperPluginYaml {
    name = rootProject.name
    main = "re.neotamia.plugintemplate.core.PluginTemplatePlugin"
    load = BukkitPluginYaml.PluginLoadOrder.STARTUP
    apiVersion = "1.21"
    version = project.version.toString()
}

bukkitPluginYaml {
    name = rootProject.name
    main = "re.neotamia.plugintemplate.core.PluginTemplatePlugin"
    load = BukkitPluginYaml.PluginLoadOrder.STARTUP
    apiVersion = "1.21"
    version = project.version.toString()
=======
plugins {
    // Gives this project the `check` and `build` lifecycle tasks. It applies nothing else.
    base
}

// Three build-wide rules live here, because no single module can enforce them.
//
// 1. Every module that applies `plugintemplate-kotlin-provided` registers a `checkNoKotlinRuntime` task.
//    This aggregator collects them, so that one publication waits for all of them: a module must not
//    publish while another one still leaks the Kotlin runtime.

// `<prefix>-publish` makes every publish task depend on this aggregator, which depends on the check
// of every module: the task collection is live, so a module configured later is still picked up.
// The aggregator carries neither `group` nor `description` on purpose: `CheckNoKotlinRuntimeTask`
// already declares them, and this task exists only as a dependency target.
tasks.register("checkNoKotlinRuntime") {
    dependsOn(subprojects.map { it.tasks.withType(CheckNoKotlinRuntimeTask::class.java) })
}

// 2. Gradle only *assembles* `buildSrc`, it never checks it, so the tests of the build logic ran
//    nowhere: `./gradlew build` was green with a broken reader. `check` now runs them in a nested
//    build, which is the only way to reach another build from a build script.
val buildSrcTest = tasks.register<GradleBuild>("buildSrcTest") {
    dir = file("buildSrc")
    buildName = "buildSrc-test"
    tasks = listOf("test")
    group = "verification"
    description = "Runs the tests of the build logic in buildSrc."
}

tasks.named("check") {
    dependsOn(buildSrcTest)
}

// 3. The `pre-push` hook of `.githooks` runs `check`, but `core.hooksPath` is a setting of the clone,
//    and writing it is the contributor's call: `./gradlew installGitHooks` does it once, explicitly,
//    and nothing else ever does. The task refuses a work tree whose root is not this build (a vendored
//    copy, an `includeBuild`) and fails, keeping another hooks path, unless `-Pforce` is given.
tasks.register<InstallGitHooksTask>("installGitHooks") {
    projectDirectory = layout.projectDirectory
    force = providers.gradleProperty("force").map { it != "false" }.orElse(false)
>>>>>>> template
}
