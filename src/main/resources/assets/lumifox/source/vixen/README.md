# Vixen integration source notes

This directory preserves the upstream Vixen Figura source used as the basis for the LumiFox entity integration.

## Preserved upstream files

- `model.bbmodel`: complete original Blockbench project, including its 64×64 texture slots, original outliner/bone hierarchy, pivots and 43 animation clips.
- `scripts/`: original Figura Lua source. These scripts document the source animation selection, blending and tail-physics behavior. Figura runtime APIs are not available in NeoForge, so these scripts are retained for reference and must be adapted to Java/GeckoLib rather than executed as Lua.

## Generated runtime assets

- `assets/lumifox/geo/vixen.geo.json` is generated from the source model. It retains the original named bones, pivots, cube bounds, per-face UV rectangles and element pivots/rotations.
- `assets/lumifox/animations/vixen.animation.json` contains all 43 source animation clips and their bone keyframes.
- The three planar mesh details in the BBModel are represented by zero-depth GeoCubes with face UV mappings so their original silhouettes and texture regions remain in the GeckoLib model. They are not replaced with hand-designed character parts.

The original BBModel remains the canonical reference. Do not remodel the character manually or edit generated geometry without updating the source mapping.

## Chosen appearance

The mod uses the upstream `Rebecca` appearance, which the upstream `scripts/skins.lua` selects as its initial skin. The original 64×64 base and sleeping PNGs are preserved separately in the LumiFox entity texture directory.

## Integration constraints

- Keep the original BBModel as the canonical source of geometry, pivots, UVs and keyframes.
- Preserve the original texture pixels and UV coordinates.
- Keep the original Figura scripts as reference, but port runtime behavior to Java.
- Port tail physics using the entity's body rotation and velocity rather than running Figura Lua.
- The Vixen model/texture assets remain CC BY-SA 4.0; the retained Lua source remains under the upstream MIT license.

Upstream: https://github.com/Gilgames32/vixen
