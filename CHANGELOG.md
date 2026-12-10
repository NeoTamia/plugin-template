# Changelog

## [0.1.0](https://github.com/NeoTamia/plugin-template/compare/v0.0.1...v0.1.0) (2026-12-10)


### ✨ Features

* **build:** Sync the new build logic into generated plugins ([7aff429](https://github.com/NeoTamia/plugin-template/commit/7aff4297cc324d64521e62273ce5a4370cfd3ad7))


### 🐛 Bug Fixes

* **build:** Bring JUnit to plugintemplate-java ([1f94bc6](https://github.com/NeoTamia/plugin-template/commit/1f94bc60ad3cb6f7bb4aa85070394b71b18199f1))
* **build:** Format Java sources with palantir ([1b2e0f6](https://github.com/NeoTamia/plugin-template/commit/1b2e0f68140639f2ae442d43736ec0b228431f1b))
* **build:** Refuse `-Pplugintemplate.kotlin.stdlib=provided` ([9b9ced5](https://github.com/NeoTamia/plugin-template/commit/9b9ced501e5b31508f949a4f929b98decb966d0e))
* **ci:** Grep the setup marker where it now lives ([9b9ced5](https://github.com/NeoTamia/plugin-template/commit/9b9ced501e5b31508f949a4f929b98decb966d0e))
* **ci:** Stop renaming a Gradle property that no longer exists ([355180c](https://github.com/NeoTamia/plugin-template/commit/355180c9c4cb54fda518d1d3282aac44d2ab91f8))


### ⏪️ Reverts

* Drop the child-sync script of this template ([ef9600a](https://github.com/NeoTamia/plugin-template/commit/ef9600a5d0b9b49985ee704f0850b54f289dee9a))


### 📚 Documentation

* **AGENTS:** Update stack details to specify Kotlin 2.3 and Paper plugin ([02df476](https://github.com/NeoTamia/plugin-template/commit/02df4762af88671134df40dd366602aa76cd1868))
* Correct what the publication guard is for ([3bf3daf](https://github.com/NeoTamia/plugin-template/commit/3bf3dafc1264d39a3d9816f6cc121ac5d161ccc0))
* Cover the aggregator and the removed convention in the migration ([99697c5](https://github.com/NeoTamia/plugin-template/commit/99697c58fabcc8472e38ec07e8c8006c03e81b44))
* Document the migration of a generated plugin ([c0c4bc8](https://github.com/NeoTamia/plugin-template/commit/c0c4bc849cfcb7b222b0fb881bf268350426111f))
* Move the maintenance checklist out of the synced files ([c7c6f18](https://github.com/NeoTamia/plugin-template/commit/c7c6f18f28f1f60c25c6005cb9234bb4f94b2cca))
* **README:** Update project description to specify Spigot/Paper plugin template ([bd00415](https://github.com/NeoTamia/plugin-template/commit/bd00415f8b493e04ec4381e1f1924c135edbbc1a))
* The stdlib is embedded, there is no opt-out ([6595312](https://github.com/NeoTamia/plugin-template/commit/6595312b3d2d67438cc733996b74889006595a44))
* The stdlib switch is build-wide, `kotlinx/` is not unrelocated ([9b9ced5](https://github.com/NeoTamia/plugin-template/commit/9b9ced501e5b31508f949a4f929b98decb966d0e))


### ♻️ Code Refactoring

* Add newline at end of settings.gradle.kts file ([d45dcbc](https://github.com/NeoTamia/plugin-template/commit/d45dcbcd4b3a44df227cbe88faad592925894b6d))
* **build:** Order Spotless against clean lazily ([9b9ced5](https://github.com/NeoTamia/plugin-template/commit/9b9ced501e5b31508f949a4f929b98decb966d0e))
* **build:** Plugintemplate-kotlin always declares the stdlib as implementation ([6595312](https://github.com/NeoTamia/plugin-template/commit/6595312b3d2d67438cc733996b74889006595a44))
* **build:** Remove the plugintemplate.kotlin.stdlib property ([6595312](https://github.com/NeoTamia/plugin-template/commit/6595312b3d2d67438cc733996b74889006595a44))


### 🧪 Tests

* **build:** Guard the Java test classpath from a Java-only module ([8aa9fb0](https://github.com/NeoTamia/plugin-template/commit/8aa9fb0feeeff6fe5bf558d9b3759c7a198eb28b))
* **build:** Host the Java classpath test in a module of its own ([a8e5de5](https://github.com/NeoTamia/plugin-template/commit/a8e5de5296433c2a5ec86e995bd52202d2b29730))


### 🔧 Build System

* **deps:** Update actions/checkout digest to de0fac2 ([#6](https://github.com/NeoTamia/plugin-template/issues/6)) ([e219a69](https://github.com/NeoTamia/plugin-template/commit/e219a69b69970fa2922778869587f1712d8d15fc))
* **deps:** Update dependency com.diffplug.spotless:spotless-plugin-gradle to v8.4.0 ([#4](https://github.com/NeoTamia/plugin-template/issues/4)) ([88c0ad4](https://github.com/NeoTamia/plugin-template/commit/88c0ad4bbe5493772a6f01c8d864f5b9baf343b3))
* **deps:** Update dependency com.diffplug.spotless:spotless-plugin-gradle to v8.5.1 ([#16](https://github.com/NeoTamia/plugin-template/issues/16)) ([c727b55](https://github.com/NeoTamia/plugin-template/commit/c727b55aa4087fb59730117b747e29299045ef7f))
* **deps:** Update dependency com.diffplug.spotless:spotless-plugin-gradle to v8.6.0 ([#18](https://github.com/NeoTamia/plugin-template/issues/18)) ([c362ac8](https://github.com/NeoTamia/plugin-template/commit/c362ac85c71b25e6e3d6ebd3750fd7fc5a23fcb9))
* **deps:** Update dependency com.gradleup.shadow:shadow-gradle-plugin to v9.4.1 ([8ae7161](https://github.com/NeoTamia/plugin-template/commit/8ae7161a037d2b776ac9c05b0fa1187eddb04212))
* **deps:** Update dependency com.gradleup.shadow:shadow-gradle-plugin to v9.4.2 ([#17](https://github.com/NeoTamia/plugin-template/issues/17)) ([75795c7](https://github.com/NeoTamia/plugin-template/commit/75795c79aeaa11eadf03d7d1176aa674fc372d00))
* **deps:** Update dependency io.papermc.paperweight.userdev to v2.0.0-beta.21 ([#12](https://github.com/NeoTamia/plugin-template/issues/12)) ([efdd694](https://github.com/NeoTamia/plugin-template/commit/efdd69418b36de8caf79c8f51eef04af28f1e4f2))
* **deps:** Update dependency org.jetbrains.kotlin.jvm to v2.3.20 ([#8](https://github.com/NeoTamia/plugin-template/issues/8)) ([b4c9b6a](https://github.com/NeoTamia/plugin-template/commit/b4c9b6a4cc6572fff2db371c390012a3c3be8ea7))
* **deps:** Update dependency org.jetbrains.kotlin.jvm to v2.3.21 ([#13](https://github.com/NeoTamia/plugin-template/issues/13)) ([e9dcac4](https://github.com/NeoTamia/plugin-template/commit/e9dcac41475e17e802e7c0af3a29835b929b4f97))
* **deps:** Update gradle to v9.4.1 ([#5](https://github.com/NeoTamia/plugin-template/issues/5)) ([4e79758](https://github.com/NeoTamia/plugin-template/commit/4e79758613ffed243aba000cc97177b2a6bc5e02))
* **deps:** Update gradle to v9.5.0 ([#14](https://github.com/NeoTamia/plugin-template/issues/14)) ([3a96ee1](https://github.com/NeoTamia/plugin-template/commit/3a96ee1625d2def7a0c95b7b8b5be4b00e572dde))
* **deps:** Update ntconfig to v0.1.1 ([#9](https://github.com/NeoTamia/plugin-template/issues/9)) ([6481978](https://github.com/NeoTamia/plugin-template/commit/64819784dd84ceaa3d118746e3b0672ceeb9859b))
* Derive the plugin package, enforce relocation, fix setup rename ([60ac141](https://github.com/NeoTamia/plugin-template/commit/60ac14160ccc2d6ca1d3fd7ebd8c64d4239b9a2f))
* Drop the Kotlin stdlib opt-out ([6595312](https://github.com/NeoTamia/plugin-template/commit/6595312b3d2d67438cc733996b74889006595a44))
* Explicit conventions, opt-in publishing, enforced relocation ([15a9729](https://github.com/NeoTamia/plugin-template/commit/15a97294a467f122c58e963e9d07ee116602689d))
* **gradle:** Bump Gradle Wrapper to v9.5.1 ([4b9d5b7](https://github.com/NeoTamia/plugin-template/commit/4b9d5b77a4c02d044e35c275c36f35eb62d65ea0))
* **gradle:** Bump spotless plugin to v8.2.0 ([8e2ccd1](https://github.com/NeoTamia/plugin-template/commit/8e2ccd10397957d812dcb9e42cd522bb5d9fdbc6))
* **gradle:** Enhance dynamic group assignment and jar naming conventions ([0be4a9f](https://github.com/NeoTamia/plugin-template/commit/0be4a9fa6c6cc1d2f267d6f7928bc5ecb9ec581a))
* **gradle:** Refine group, naming conventions ([1ab10c1](https://github.com/NeoTamia/plugin-template/commit/1ab10c17c11af1e1150e98d75bf140e99e715dc8))
* **gradle:** Refine Jar task configuration for dynamic module name handling ([8baf95b](https://github.com/NeoTamia/plugin-template/commit/8baf95bdff8f7c86d5ae0cba57df8dc499def33a))
* **gradle:** Update dependency name and remove project name assignment ([451f35c](https://github.com/NeoTamia/plugin-template/commit/451f35cd47ae6651acccb5fa61679164ecc8b7b0))
* Migrate to PaperMC plugin structure and update dependencies ([0572a4d](https://github.com/NeoTamia/plugin-template/commit/0572a4d45234cf51713e066eeecc5d9183b0f28e))
* Only include the directories of modules that carry a build script ([982fb18](https://github.com/NeoTamia/plugin-template/commit/982fb18145ad829003d548c913d88e9ae58444ef))
* Pin the reusable workflow and the daemon JVM ([0613b61](https://github.com/NeoTamia/plugin-template/commit/0613b61014da578e8f15049c0344e49fbaa67d57))
* Reject the stdlib opt-out and repair the setup detection ([9b9ced5](https://github.com/NeoTamia/plugin-template/commit/9b9ced501e5b31508f949a4f929b98decb966d0e))
* Remove unused localJarRepo configuration ([533bed8](https://github.com/NeoTamia/plugin-template/commit/533bed8797a94321ecf67ad4cf6a652b6a1f0ffe))
* Shade and relocate the plugin JAR, publish modules as libraries ([bd7f845](https://github.com/NeoTamia/plugin-template/commit/bd7f845fc00a2269a199e9b2d5dd7f6571f0df34))
* Stop listing the sync config in its own three_way ([7775a1e](https://github.com/NeoTamia/plugin-template/commit/7775a1eeb59d1d63f063ba9858035569ef104608))
* Update Gradle to 9.3.0 and remove default base branch pattern in Renovate config ([2873c92](https://github.com/NeoTamia/plugin-template/commit/2873c92be20ed000d54fb218050aa7957ae35b38))


### 👷 Continuous Integration

* **build:** Add publish input to workflow ([1ab10c1](https://github.com/NeoTamia/plugin-template/commit/1ab10c17c11af1e1150e98d75bf140e99e715dc8))
* Exclude GitHub workflow files from template sync ([0f9f8db](https://github.com/NeoTamia/plugin-template/commit/0f9f8db1b5ee54cd8027cbd3f2675013c2463606))
* Explain the inert `release` input ([9b9ced5](https://github.com/NeoTamia/plugin-template/commit/9b9ced501e5b31508f949a4f929b98decb966d0e))
* **project-setup:** Add camelCase and PascalCase conversion for plugin renaming ([fd20130](https://github.com/NeoTamia/plugin-template/commit/fd201306a7dffedca57bfe8c9da88726efe323f3))
* **project-setup:** Add initial workflow ([f948092](https://github.com/NeoTamia/plugin-template/commit/f94809224463fb16a17d021d01ba4881e232d5b4))
* **project-setup:** Fix incorrect path quotation during plugin rename process ([ab3bc6e](https://github.com/NeoTamia/plugin-template/commit/ab3bc6e76b4741a9acc5a7fbda2d6c15b152fb82))
* **project-setup:** Rename PluginTemplatePlugin during setup process ([8ced46b](https://github.com/NeoTamia/plugin-template/commit/8ced46b8d4cdc0764f64e23b96c8e2b4b5368b8c))
* **project-setup:** Reorder and fix plugin rename process during setup ([30965a8](https://github.com/NeoTamia/plugin-template/commit/30965a86c549b3a4c56fd1f717ae43607f1316f7))
* **project-setup:** Update file references and rename during setup process ([25b34f4](https://github.com/NeoTamia/plugin-template/commit/25b34f400cc875f3924665185175d17a0a758ecb))
* **project-setup:** Use PascalCase for plugin renaming during setup ([a89cb4b](https://github.com/NeoTamia/plugin-template/commit/a89cb4b63b4b3226f45a47f1e4ba17b864a23891))
* Pull parent template updates into this repository ([24863f9](https://github.com/NeoTamia/plugin-template/commit/24863f94803586e6e292f62a706657afacdf4122))
* Sync generated repositories from this template ([de7883f](https://github.com/NeoTamia/plugin-template/commit/de7883fd4ab11f9071e682d6c4a7ec619a92b566))
* Three-way merge customized files from the parent template ([29f1dc4](https://github.com/NeoTamia/plugin-template/commit/29f1dc44632c6ac34d9c0c1c07f85ccdb2cc3512))
* **workflows:** Remove redundant build command in build.yml ([7a4c0cf](https://github.com/NeoTamia/plugin-template/commit/7a4c0cf14ae6587f4deccbe3a658bd9d82085865))
