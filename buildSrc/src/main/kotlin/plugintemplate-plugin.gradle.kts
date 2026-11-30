import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.gradle.api.component.AdhocComponentWithVariants

plugins {
    id("plugintemplate-build")
    id("com.gradleup.shadow")
}

// A Paper plugin is deployed as a single JAR, so Shadow belongs here and only here: the shaded
// JAR *is* the artifact that ends up in `plugins/`. Library modules use `plugintemplate-build`
// and are published unshaded.
tasks.withType<ShadowJar> {
    archiveClassifier.set("")

    // `ntconfig` finds its format implementations through `ServiceLoader`, so the service files
    // have to be merged and rewritten when the packages below are relocated.
    mergeServiceFiles()

    // Everything embedded is relocated into the plugin's own namespace so two plugins shipping
    // different versions of the same library cannot collide. Not relocated on purpose:
    //  - the Paper API: it is `compileOnly`, provided by the server;
    //  - the Kotlin stdlib: Bukkit gives every plugin its own class loader, so an unrelocated
    //    copy cannot clash with another plugin, while relocating `kotlin.*` breaks `@Metadata`
    //    and reflection used by Kotlin compiler-generated code.
    relocate("re.neotamia.config", "re.neotamia.plugintemplate.libs.ntconfig")
    relocate("re.neotamia.nightconfig", "re.neotamia.plugintemplate.libs.nightconfig")
    relocate("org.snakeyaml", "re.neotamia.plugintemplate.libs.snakeyaml")
}

// The thin JAR is only kept around for debugging; the shaded one takes the plain name.
tasks.named<Jar>("jar") {
    archiveClassifier.set("stripped")
}

// The shaded JAR is a deployable plugin, not a library: publishing it as a `shadowRuntimeElements`
// variant would make consumers depend on the bundled dependencies under the plugin's coordinates.
// Shadow registers that variant late, so the skip has to be configured once it exists.
project.afterEvaluate {
    components.named<AdhocComponentWithVariants>("java") {
        withVariantsFromConfiguration(configurations.named("shadowRuntimeElements").get()) { skip() }
    }
}

// `build/repo` is uploaded by the CI as the plugin download, so it must contain the shaded JAR
// and not the thin one. This task only exists for the plugin project: the library modules of
// this template are not deployed on their own.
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

tasks.build {
    dependsOn(tasks.shadowJar)
    finalizedBy(copyJars)
}
