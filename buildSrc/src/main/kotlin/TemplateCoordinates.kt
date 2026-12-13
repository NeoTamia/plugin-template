<<<<<<< dest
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
=======
// Template-specific values. Everything else in `buildSrc` is shared verbatim with the other
// NeoTamia templates, so keep this file to literals and leave the convention scripts untouched.

/** Archive base name, and prefix of every module archive. */
const val TEMPLATE_NAME = "plugin-template"

/** Root package of the template, and Maven group of the root project. */
>>>>>>> template
const val TEMPLATE_GROUP = "re.neotamia.plugintemplate"

/** POM `<name>` prefix. */
const val TEMPLATE_DISPLAY_NAME = "PluginTemplate"

/** POM `<description>` prefix. */
const val TEMPLATE_TITLE = "plugin-template"

/** GitHub repository used by the POM url and scm sections. */
const val TEMPLATE_REPO = "NeoTamia/plugin-template"

/** Developer id of the POM. */
const val TEMPLATE_OWNER = "NeoTamia"
<<<<<<< dest
=======

// The license of the POM. This repository is GPL-3.0; a generated project that keeps another license
// changes these two values together with the `LICENSE` file, like the other template constants.

/** POM `<license>` name. */
const val TEMPLATE_LICENSE_NAME = "GNU General Public License v3.0"

/** POM `<license>` url. */
const val TEMPLATE_LICENSE_URL = "https://www.gnu.org/licenses/gpl-3.0.txt"
>>>>>>> template
