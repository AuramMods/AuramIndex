# AuramIndex

AuramIndex owns JEI startup, search and crafting indexes, creative tabs, join snapshots, FTB quest definitions and Forge config sync.

Install the same production jar on both sides with AuramCore 1.0.434 or later and AuramInterface 1.x. Older releases of Core already include this functionality. Core supplies the creative category, component items and current smooth scroll settings on the client. JEI and FTB Quests remain optional. Retain the `auram:` channel names and bundled `auram/join-recipes.v1.gz`. `tools/prepare_join_recipes.py` builds that separate network optimization from an explicit Minecraft directory. Do not run it as part of a release.

Clients with JEI need the matching Auram pack's `config/auram/jei` directory. The manifest supplies the pack version and numbered gzip parts. Before title or Quick Play, `JeiPreload` supplies a temporary registration context to stock JEI, then releases it. It keeps the JEI starter alive for the lifetime of the catalog because Forge holds only weak references to JEI's input and rendering listeners. Gameplay sync is independent. No catalog is generated or repaired by joining, and server reloads never change the displayed pack recipes. Restart for a new pack or search language.

To author data, use `-Dauram.jei.export=/absolute/path/to/catalog.gz` on a disposable full pack client and enter a fresh singleplayer world. Wait for `Exported Auram JEI catalog`, quit, remove the flag and use Auram's `scripts/install_jei_catalog.py` as described in its `docs/WORLD_STARTUP.md`. Plugin codecs and mixins target the versions in that pack. Update both sides of the format and regenerate when changing them. The pinned compile-only plugin jars are not bundled into AuramIndex.

Build for Minecraft 1.20.1 and Forge 47.4.10 with Java 17 and `./gradlew clean build --no-daemon`. Publish the reobfuscated `AuramIndex-<version>.jar` from `build/libs`, not a development or slim jar. Set `mod_version` in `gradle.properties` for later releases.
