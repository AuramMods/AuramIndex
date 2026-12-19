# AuramIndex

AuramIndex owns JEI startup, search and crafting indexes, creative tabs, join snapshots, FTB quest definitions and Forge config sync.

Install `AuramIndex-1.0.0.jar` on both sides with AuramCore 1.0.434 or later and AuramInterface 1.x. Older releases of Core already include this functionality. Core supplies the creative category, component items and current smooth scroll settings on the client. JEI and FTB Quests remain optional. Retain the `auram:` channel names, versioned cache files and bundled `auram/join-recipes.v1.gz`. `tools/prepare_join_recipes.py` builds that cold-start catalog from an explicit Minecraft directory. Do not run it as part of a release.

Build for Minecraft 1.20.1 and Forge 47.4.10 with Java 17 and `./gradlew clean build --no-daemon`. Publish the reobfuscated `AuramIndex-<version>.jar` from `build/libs`, not a development or slim jar. Set `mod_version` in `gradle.properties` for later releases.
