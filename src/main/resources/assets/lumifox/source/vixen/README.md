# Vixen integration source notes

This directory preserves the upstream Vixen Figura source used as the basis for the LumiFox entity integration.

## Preserved upstream files

- `model.bbmodel`: complete original Blockbench project, including its 64×64 UV texture slots, 28 named bones/groups and 43 animation clips.
- `scripts/`: original Figura Lua source. These scripts document the source animation selection, blending and tail-physics behavior. Figura runtime APIs are not available in NeoForge, so these scripts are retained for reference and must be adapted to Java/GeckoLib rather than executed as Lua.

## Chosen appearance

The mod uses the upstream `Rebecca` appearance, which the upstream `scripts/skins.lua` selects as its initial skin. The original 64×64 base and sleeping PNGs are preserved separately in the LumiFox entity texture directory.

## Integration constraints

- Do not remodel the character by manually rebuilding its cubes.
- Keep the original BBModel as the canonical source of geometry, pivots, UVs and keyframes.
- Generated runtime assets must be reproducible from that source.
- Preserve mesh elements as meshes; do not silently discard or replace them with approximate boxes.
- Convert Figura-only animation control and tail physics to the Minecraft entity's animation state and velocity.
- The Vixen model/texture assets remain CC BY-SA 4.0; the retained Lua source remains under the upstream MIT license.

Upstream: https://github.com/Gilgames32/vixen
