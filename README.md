# LumiFox

LumiFox is a NeoForge mod for Minecraft 1.21.1 that adds an independent anthropomorphic fox mob.

## Model and animation

The current integration is based on the original Vixen Figura avatar by Gilgames32, with the original model and animation concept credited to Rohan. The mod uses the original Rebecca orange/red appearance.

- Canonical Blockbench source: `src/main/resources/assets/lumifox/source/vixen/model.bbmodel`
- Generated GeckoLib geometry: `assets/lumifox/geo/vixen.geo.json`
- Generated GeckoLib animations: `assets/lumifox/animations/vixen.animation.json`
- Original Rebecca textures: `assets/lumifox/textures/entity/vixen_rebecca.png` and `vixen_rebecca_sleep.png`
- 43 animation clips are carried over from the Blockbench source.
- Original Figura Lua scripts are retained as reference. NeoForge does not run Figura Lua; behavior and tail physics must be adapted to Java.

The generated geometry retains the source bone hierarchy, pivots, cube UV faces and planar mesh details. The original BBModel is kept in the repository so the generated files can be checked against the source rather than manually remodeling the fox.

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.268 or compatible 21.1 release
- GeckoLib 4.9.6 or newer for NeoForge 1.21.1

GeckoLib is a required runtime dependency and must be installed alongside LumiFox.

## Running from source

- Use Java 21.
- Run `./gradlew runClient` to launch a development client.
- Run `./gradlew build` to create the mod jar in `build/libs`.

The LumiFox spawn egg is available in the **Spawn Eggs** creative tab. You can also use `/summon lumifox:lumi_fox`.

## GitHub builds and releases

Every pull request targeting `main` runs the build workflow and uploads a test artifact to its workflow run.

Every push to `main` runs the release workflow. It reads `mod_version` from `gradle.properties`, creates the matching `v<version>` tag if needed, builds the mod, and publishes a GitHub Release with the JAR attached and generated release notes.

## Credits and licenses

See [CREDITS.md](CREDITS.md) and the included `LICENSES/VIXEN-CC-BY-SA-4.0.txt` / `LICENSES/VIXEN-MIT.txt` files for full Vixen attribution and license texts. The Vixen visual assets remain CC BY-SA 4.0; the original Figura scripts are MIT-licensed.
