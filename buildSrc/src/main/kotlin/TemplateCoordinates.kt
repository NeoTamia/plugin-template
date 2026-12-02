// Template-specific values. Everything else in `buildSrc` is shared with the other NeoTamia
// templates, so keep this file to literals and leave the convention scripts untouched.
//
// The project-setup workflow rewrites every literal below: `TEMPLATE_GROUP` is the plugin's own
// package, `TEMPLATE_NAME` and `TEMPLATE_DISPLAY_NAME` the archive and POM prefixes,
// `TEMPLATE_TITLE` and `TEMPLATE_REPO` the description and the repository links. Anything derived
// from them follows a generated project automatically.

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
