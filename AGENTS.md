# AI Agent Guidelines

All AI agents (Claude, Gemini, Codex, Junie, etc.) working on this project must follow these rules:

## Technical Context
- **Stack**: Kotlin 2.3, Minecraft plugin (Paper), Gradle, Multi-module project.
- **Project Structure**: 
  - Modules are located in the `modules/` directory.
  - Core logic resides in `modules/core`.
  - Build logic and common configurations are in `buildSrc`:
    - `plugintemplate-build` is the library convention, applied by `modules` and `modules/core`;
    - `plugintemplate-plugin` adds Shadow on top of it and is applied by the root project only.
- **Tooling**:
  - Uses Gradle toolchains for JDK 21.
  - Shadow plugin for the plugin JAR. The shaded JAR is *the* deployed artifact: it replaces the
    plain name, `build` depends on `shadowJar`, `copyJars` copies it to `build/repo` for the CI and
    the thin JAR is kept as a `-stripped` classifier. Everything shaded in is relocated under
    `re.neotamia.plugintemplate.libs.*` and service files are merged. Not relocated: the Paper API
    (`compileOnly`, provided by the server) and the Kotlin stdlib, which is embedded because Paper
    provides none and Bukkit isolates each plugin in its own class loader.
  - The shaded JAR is not published as a library variant, so no consumer gets the bundled
    dependencies under the plugin's coordinates. The `plugintemplate-build` modules are published
    as plain libraries (no shaded JAR, no `shadowRuntimeElements` variant) and declare the Kotlin
    stdlib as `implementation` when they ship Kotlin in `main`.
  - Spotless for code formatting and linting.

## Development Rules
1. **Code Style**: 
   - Strictly follow the styles enforced by Spotless (ktlint for Kotlin, Cleanthat for Java).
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
