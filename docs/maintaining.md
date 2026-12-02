# Maintaining this template

`plugin-template` is itself a child of [`kotlin-template`](https://github.com/NeoTamia/kotlin-template):
the `template-sync` workflow pulls its parent into a pull request here. That pull request is
**reviewed by hand**, and this page is the checklist.

## Why it cannot be automated

`sync.mjs` applies the strategies of the **source**: `loadConfig(sourceRoot)` (`sync.mjs:264`) decides
what is copied and how, on the files the parent changed since the recorded baseline. This
repository's `.github/template-sync.yml` is only read by `resolveParent` (`sync.mjs:183`) for
`source`, `source_ref` and `prefer_branch`. Two consequences:

- an `exclude` here would be ignored for what the parent sends;
- the parent cannot exclude anything for this one child either, because its own config is shared with
  the libraries it generates, which do need what this template must drop.

So the filtering happens in review, not in configuration.

## What the pull request brings

The parent is the build of a JVM library; this repository is the build of a Paper plugin. A sync
proposal typically touches the files below.

| File | What to do |
| --- | --- |
| `buildSrc/src/main/kotlin/<slug>-kotlin-provided.gradle.kts` | Delete. There is no `-kotlin-provided` here: every module ends up in the shaded JAR and Paper provides no Kotlin runtime, so there is nothing to opt out of. |
| `buildSrc/src/main/kotlin/CheckNoKotlinRuntimeTask.kt`, `KotlinRuntimeLeaks.kt` | Delete. Only the convention above registers them. |
| `buildSrc/src/main/kotlin/<slug>-kotlin.gradle.kts` | Keep ours. This template's `plugintemplate-kotlin` embeds the runtime; the parent's splits it between two conventions. |
| `buildSrc/build.gradle.kts` | Keep ours. A three-way merge of the `dependencies { }` block drops `implementation(libs.shadowGradlePlugin)`, and `plugintemplate-plugin` no longer compiles. |
| `buildSrc/src/main/kotlin/TemplateCoordinates.kt` | Keep ours: name, title, repository and the `re.neotamia.plugintemplate` package belong to this template. |
| `build.gradle.kts` (root) | Keep ours: the Paper plugins, `plugintemplate-plugin` and `extra["localJarRepo"]` are specific to a plugin build. |
| `gradle.properties` | Keep ours: the stdlib note mentions the conventions of this template, and the Paper keys are not the parent's. |
| `gradle/libs.versions.toml` | Merge by hand. Take the parent's bumps for the shared plugins (`kotlin`, `spotless`, `versionsChecker`); keep `shadow`, `paperweight`, `runPaper`, `resourceFactory`, `papermc` and the `ntconfig` entries. |
| `AGENTS.md`, `CONTRIBUTING.md` | Three-way merge. The parent documents libraries, this template documents a plugin: keep the CI, publishing and migration sections of this side. |
| `buildSrc/settings.gradle.kts`, `gradle/gradle-daemon-jvm.properties`, `.editorconfig`, `CODE_OF_CONDUCT.md` | Take the parent's version, they are identical by design. |

`modules/**`, `README.md` and `.github/**` are excluded from the sync and never appear in the diff.

## After the merge

```bash
./gradlew spotlessApply clean build
```

A generated plugin that received the new build logic needs three manual steps too, see
[Migrating a generated project](../CONTRIBUTING.md#migrating-a-generated-project).
