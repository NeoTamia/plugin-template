# AI Agent Guidelines

All AI agents (Claude, Gemini, Codex, Junie, etc.) working on this project must follow these rules:

## Technical Context
- **Stack**: Kotlin 2.3, Minecraft plugin (Paper), Gradle, Multi-module project.
- **Project Structure**: 
  - Modules are located in the `modules/` directory.
  - Core logic resides in `modules/core`.
  - Build logic lives in `buildSrc` as one convention plugin per concern, chosen by each project in
    its `plugins {}` block:
    - `plugintemplate-java` - plain Java module (shared base: coordinates, repositories, Paper API,
      test setup, `spotless`);
    - `plugintemplate-kotlin` - module with production Kotlin. Applies `kotlin("jvm")` *before*
      `plugintemplate-java` and declares the Kotlin stdlib as `implementation`;
    - `plugintemplate-kotlin-tests` - module whose tests are Kotlin and whose production code is
      Java, enforced by a `checkNoKotlinInMain` task;
    - `plugintemplate-publish` - opt-in Maven publication. Nothing is published by default, and the
      plugin project and the `:modules` aggregator never apply it: their JARs are release artifacts;
    - `plugintemplate-plugin` - the deployed plugin JAR. Applied by the root project only.
  - **Kotlin stdlib**: `plugintemplate-kotlin` declares the stdlib as `implementation`, so the
    plugin embeds it and a published module gets it as a runtime dependency. Library modules
    whose runtime already provides it can opt out with
    `-Pplugintemplate.kotlin.stdlib=provided` (`compileOnly` + `testImplementation`, and
    nothing in the POM). It is a build-wide Gradle property: Gradle only reads the root
    `gradle.properties` (and the one in `GRADLE_USER_HOME`), so a `gradle.properties` placed in
    a module is ignored and there is no per-module switch. Never use it for a standalone
    module: consumers then fail with `NoClassDefFoundError: kotlin/jvm/internal/Intrinsics`.
    `plugintemplate-plugin` rejects the `provided` value, because the deployed plugin must
    embed its runtime.
  - Kotlin is never autodetected: the language support comes from the plugin a module applies.
    `plugintemplate-java` and `plugintemplate-kotlin-tests` fail `check` when `src/main` contains a
    `.kt` file.
- **Tooling**:
  - Uses Gradle toolchains for JDK 21.
  - Shadow plugin for the plugin JAR. The shaded JAR is *the* deployed artifact: it replaces the
    plain name, `build` depends on `shadowJar`, `copyJars` copies it to `build/repo` for the CI and
    the thin JAR is kept as a `-stripped` classifier.
  - Relocation is **not** total. Relocated into `re.neotamia.plugintemplate.libs.*`:
    `re.neotamia.config`, `re.neotamia.nightconfig` and `org.snakeyaml`, with service files merged.
    Deliberately left unrelocated: the Paper API (`compileOnly`, provided by the server) and the
    Kotlin stdlib (Paper provides none, so it is embedded, and relocating `kotlin.*` breaks
    `@Metadata` and reflection). Relocation is mandatory, not cosmetic: a Bukkit `plugin.yml` load
    resolves plugin classes through a shared lookup, so two plugins embedding different versions of
    one library collide; only a `paper-plugin.yml` load isolates each plugin. `org.jetbrains.annotations`
    and `org.intellij.lang.annotations` are dropped, they are compile-time only.
  - A dependency added to a module is embedded by `shadowJar` automatically. Because Shadow's auto
    relocation cannot exclude `kotlin/`, the relocation list stays explicit and the
    `checkShadedPluginJar` task fails `check` when the JAR contains an entry outside the expected
    packages, or when `plugin.yml`, `paper-plugin.yml` or the embedded `kotlin/Unit.class` is
    missing. Add a `relocate(...)` line rather than widening the allow-list.
  - The shaded JAR is never published as a library variant (`addShadowVariantIntoJavaComponent` is
    off), so no consumer gets the bundled dependencies under the plugin's coordinates.
  - Spotless, on Unix line endings, with the steps that are actually configured: Java gets
    `removeUnusedImports`, then `cleanthat`, `formatAnnotations` and `palantirJavaFormat`;
    Kotlin and the Gradle scripts (`*.gradle.kts`) get `ktlint`. Spotless and the
    resource-factory tasks run after `clean` so that `./gradlew spotlessApply clean build` cannot
    ship a JAR without `plugin.yml`.
  - `.github/**` is not rewritten by the project-setup workflow: comments and docs there say
    `<prefix>-publish` instead of a concrete plugin id, because the file keeps the template name.

## Development Rules
1. **Code Style**: 
   - Strictly follow the styles enforced by Spotless (`removeUnusedImports`, `cleanthat`,
     `formatAnnotations` and `palantirJavaFormat` for Java, `ktlint` for Kotlin and
     `*.gradle.kts`).
   - Always run `./gradlew spotlessApply` after any code modification.
   - Use Unix (LF) line endings.
2. **Kotlin Best Practices**:
   - Use `val` instead of `var` whenever possible.
   - Provide KDoc for all public APIs.
   - Use Type-safe project accessors when referencing modules.
3. **Testing**:
   - Use JUnit Platform for all tests.
   - Place tests in the appropriate `src/test/kotlin` or `src/test/java` directories.
   - Verify changes by running `./gradlew build` or `./gradlew test` before finalizing tasks.
4. **Project Integrity**:
   - Do not bypass Spotless checks unless explicitly instructed.
   - Ensure all new dependencies are added to `gradle/libs.versions.toml`.
