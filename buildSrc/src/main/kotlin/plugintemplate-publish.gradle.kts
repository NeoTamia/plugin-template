import org.gradle.internal.extensions.stdlib.capitalized

plugins {
    // Publishing is opt-in: a module gets a publication only when it applies this plugin. Projects
    // that are not meant to be distributed never publish anything by accident, and `publish` fails
    // loudly instead of succeeding without publishing, see the check in the root build script.
    //
    // The plugin project itself does not apply this: its JAR is a release artifact, not a Maven
    // artifact. Neither does the `:modules` aggregator, which is an empty JAR.
    `maven-publish`
}

// Configure once the Java plugin is there, so that applying this plugin before `plugintemplate-java`
// (or `plugintemplate-kotlin`) cannot capture an incomplete component.
plugins.withId("java") {
    publishing {
        repositories {
            mavenLocal()
            maven {
                val repository = System.getProperty("repository.name", "snapshots")
                name = "neotamia${repository.capitalized()}"
                url = uri("https://repo.neotamia.re/$repository")
                credentials(PasswordCredentials::class) {
                    username = (findProperty("${name}Username") ?: System.getenv("MAVEN_USERNAME")) as String?
                    password = (findProperty("${name}Password") ?: System.getenv("MAVEN_PASSWORD")) as String?
                }
            }
        }

        publications {
            create<MavenPublication>("mavenJava") {
                // `base` is not applied by `maven-publish`, hence the explicit lookup. The archive
                // name keeps the template's casing, the artifact coordinate is kebab-case.
                artifactId = extensions.getByType<BasePluginExtension>().archivesName.get()
                    .replace(Regex("(?<=[a-z])(?=[A-Z])"), "-")
                    .lowercase()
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
