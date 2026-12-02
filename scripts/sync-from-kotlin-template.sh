#!/usr/bin/env bash
# Pull the shared build logic from kotlin-template, the parent of this template.
#
# Why this script exists, from `actions/template-sync/sync.mjs`:
#
#   const sourceConfig = loadConfig(sourceRoot);
#
# A child is synced with the *parent's* config: `classifyFile` (exclude / merge_toml / three_way /
# overwrite), `mapPath` and `substitute` all run against it. The child's own
# `.github/template-sync.yml` is only read by `resolveParent`, for `source`, `source_ref` and
# `prefer_branch`. So a child cannot exclude anything from the parent, and the parent cannot exclude
# anything for one child only: its config is shared with the libraries it generates.
#
# The two differences below therefore belong to the child, after the sync:
#
#  1. `<prefix>-kotlin-provided` does not exist in this template. Every module ends up inside the
#     shaded JAR and Paper provides no Kotlin runtime, so there is nothing to opt out of, and the
#     parent's `checkNoKotlinRuntime` has nothing to verify here.
#  2. Shadow is this template's business: `buildSrc/build.gradle.kts` is a three-way file on the
#     parent's side, and merging the `dependencies { }` block drops
#     `implementation(libs.shadowGradlePlugin)`, which breaks `plugintemplate-plugin`.
#
# Usage: scripts/sync-from-kotlin-template.sh [path-to-kotlin-template-checkout] [extra sync.mjs args]
set -euo pipefail

source_root=${1:-../kotlin-template}
shift || true
sync_tool=${TEMPLATE_SYNC:-../actions/template-sync/sync.mjs}

node "$sync_tool" \
  --source "$source_root" \
  --dest . \
  --dest-repo NeoTamia/plugin-template \
  --template-repo NeoTamia/kotlin-template \
  "$@"

rm -f buildSrc/src/main/kotlin/*-kotlin-provided.gradle.kts
rm -f buildSrc/src/main/kotlin/CheckNoKotlinRuntimeTask.kt
rm -f buildSrc/src/main/kotlin/KotlinRuntimeLeaks.kt
rm -rf buildSrc/src/test/kotlin

#  3. These files are this template's own: a Paper build script cannot take the parent's version, and
#     the three-way merge leaves conflict markers in them, which break the build. Restoring them also
#     resolves those conflicts, so the remaining diff is exactly what the parent has to offer.
git checkout -- \
  AGENTS.md \
  CONTRIBUTING.md \
  build.gradle.kts \
  buildSrc/build.gradle.kts \
  buildSrc/src/main/kotlin/TemplateCoordinates.kt \
  buildSrc/src/main/kotlin/plugintemplate-*.gradle.kts \
  gradle.properties \
  gradle/libs.versions.toml

git status --short
