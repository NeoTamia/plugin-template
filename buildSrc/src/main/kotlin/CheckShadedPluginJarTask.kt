import java.util.zip.ZipFile
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Checks the shaded plugin JAR before it is considered built.
 *
 * Two things go wrong silently otherwise:
 *  - the JAR ships without `plugin.yml` when `clean` ran after the descriptor generation, and a
 *    Paper server then refuses to load it, or without the embedded Kotlin runtime, which fails
 *    on the first Kotlin class instead;
 *  - a dependency added later is embedded without being relocated, which only shows up as a
 *    `NoSuchMethodError` on a server running another plugin with the same library.
 *
 * Both checks run on the JAR itself, so they cannot drift from what is actually shipped.
 */
abstract class CheckShadedPluginJarTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val jarFile: RegularFileProperty

    /** Entries that must exist, e.g. the plugin descriptor. */
    @get:Input
    abstract val requiredEntries: ListProperty<String>

    /** Glob patterns every other entry has to match, e.g. the relocated packages. */
    @get:Input
    abstract val allowedEntryPatterns: ListProperty<String>

    init {
        group = "verification"
        description = "Checks the shaded plugin JAR for its descriptor and for unrelocated packages."
    }

    @TaskAction
    fun verify() {
        val entries = ZipFile(jarFile.get().asFile).use { zip ->
            zip.entries().toList().map { it.name }.filterNot { it.endsWith("/") }
        }

        val missing = requiredEntries.get().filter { it !in entries }
        if (missing.isNotEmpty()) {
            throw GradleException(
                buildString {
                    appendLine("The shaded plugin JAR is missing ${missing.joinToString(", ")}.")
                    appendLine("A Paper server needs both the descriptor and the embedded Kotlin runtime, since it")
                    appendLine("provides neither. A missing descriptor usually means it was generated and then")
                    appendLine("deleted by `clean`: check that the resource-factory plugin is applied to the project")
                    appendLine("that produces the JAR. A missing `kotlin/Unit.class` means the stdlib is not embedded:")
                    appendLine("check that the project applies `plugintemplate-kotlin`.")
                }
            )
        }

        val patterns = allowedEntryPatterns.get().map { globToRegex(it) }
        val unexpected = entries.filter { entry -> patterns.none { it.matches(entry) } }.sorted()
        if (unexpected.isNotEmpty()) {
            throw GradleException(
                buildString {
                    appendLine("The shaded plugin JAR contains entries that are neither relocated nor expected:")
                    unexpected.take(20).forEach { appendLine("  - $it") }
                    if (unexpected.size > 20) appendLine("  ... and ${unexpected.size - 20} more")
                    appendLine()
                    appendLine("Every library embedded in the plugin must be relocated, otherwise it clashes with the same")
                    appendLine("library shipped by another plugin. Add a relocation next to the existing ones in")
                    appendLine("buildSrc/src/main/kotlin/plugintemplate-plugin.gradle.kts:")
                    appendLine()
                    appendLine("    relocate(\"<package>\", \"<prefix>.libs.<name>\")")
                    appendLine()
                    appendLine("or exclude the entry when it is not needed at runtime.")
                }
            )
        }
    }
}

/** Minimal glob support (`*` = one path segment, `**` = any depth), enough for jar entries. */
private fun globToRegex(glob: String): Regex {
    val regex = StringBuilder()
    var index = 0
    while (index < glob.length) {
        val char = glob[index]
        when {
            char == '*' && index + 1 < glob.length && glob[index + 1] == '*' -> {
                regex.append(".*")
                index += 2
            }
            char == '*' -> {
                regex.append("[^/]*")
                index++
            }
            char == '.' -> {
                regex.append("\\.")
                index++
            }
            else -> {
                regex.append(Regex.escape(char.toString()))
                index++
            }
        }
    }
    return Regex(regex.toString())
}
