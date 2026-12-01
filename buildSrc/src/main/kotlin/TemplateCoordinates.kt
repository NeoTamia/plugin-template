// Template-specific values. Everything else in `buildSrc` is shared with the other NeoTamia
// templates, so keep this file to literals and leave the convention scripts untouched.
//
// `TEMPLATE_GROUP` is also the plugin's own package: the project-setup workflow renames it (and
// only it), so everything derived from it follows a generated project automatically.

/** Archive base name, and prefix of every module archive. */
const val TEMPLATE_NAME = "PluginTemplate"

/** Root package of the plugin, and Maven group of the root project. */
const val TEMPLATE_GROUP = "re.neotamia.plugintemplate"

/** POM `<name>` prefix. */
const val TEMPLATE_DISPLAY_NAME = "PluginTemplate"

/** POM `<description>` prefix. */
const val TEMPLATE_TITLE = "plugin-template"

/** GitHub repository used by the POM url and scm sections. */
const val TEMPLATE_REPO = "NeoTamia/plugin-template"

/** Developer id of the POM. */
const val TEMPLATE_OWNER = "NeoTamia"

/**
 * Build-wide Gradle property that switches the Kotlin stdlib of `plugintemplate-kotlin` from
 * `implementation` to `compileOnly` + `testImplementation`, for modules whose runtime already
 * provides it: `-Pplugintemplate.kotlin.stdlib=provided`. Build-wide because Gradle only reads the
 * root `gradle.properties`, so it applies to every module and cannot be set per module.
 * `plugintemplate-plugin` rejects the `provided` value for the deployed plugin.
 */
const val KOTLIN_STDLIB_PROPERTY = "plugintemplate.kotlin.stdlib"
