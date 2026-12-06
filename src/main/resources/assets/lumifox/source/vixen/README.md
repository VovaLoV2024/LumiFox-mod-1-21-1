# Vixen integration source notes

This directory preserves the upstream Vixen Figura source used as the basis for the LumiFox entity integration.

## Preserved upstream files

- `model.bbmodel`: complete original Blockbench project, including its 64×64 texture slots, original outliner/bone hierarchy, pivots and 43 animation clips.
- `scripts/`: original Figura Lua source. These scripts document the source animation selection, blending and tail-physics behavior. Figura runtime APIs are not available in NeoForge, so the scripts are retained for reference and adapted to Java/GeckoLib rather than executed as Lua.

## Generated runtime assets

- `assets/lumifox/geo/vixen.geo.json` is generated from the source model. It retains the original named bones, pivots, cube bounds, per-face UV rectangles and element pivots/rotations.
- `assets/lumifox/animations/vixen.animation.json` contains all 43 source animation clips and their bone keyframes.
- The three planar mesh details in the BBModel are represented by zero-depth GeoCubes with face UV mappings so their source silhouettes and texture regions remain in the GeckoLib model. They are not replaced with hand-designed character parts.
- The original hidden `Target` helper bone remains in the armature and animation data, but its hidden helper cube is not rendered.

The original BBModel remains the canonical reference. Regenerate the runtime files with `node tools/convert_vixen_bbmodel.mjs` from the repository root. Do not remodel the character manually or edit generated geometry without updating the source mapping.

## Chosen appearance

The mod uses the upstream `Rebecca` appearance, which the upstream `scripts/skins.lua` selects as its initial skin. The original 64×64 base and sleeping PNGs are preserved separately in the LumiFox entity texture directory.

## Runtime adaptation

- The mod uses GeckoLib to render the imported geometry and play the converted animation resources.
- The locomotion controller selects source clips for idle, forward/backward walking, running, jumping, climbing, swimming, crouching, gliding and sleeping.
- Vixen's tail follow/wag algorithm from `scripts/tail.lua` is ported to Java and drives the original `Actual` and `Target` bones.
- Server-triggered actions are registered for the original wag, sitting, attack, eating/drinking and hand-pose clips.
- The original Figura Lua files are preserved as reference, not loaded or executed by the mod.

## Licensing

The Vixen model and texture assets remain CC BY-SA 4.0; the retained Lua source remains under the upstream MIT license. See the repository's `CREDITS.md` and `LICENSES/` directory.

Upstream: https://github.com/Gilgames32/vixen
