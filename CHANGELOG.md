# Changelog

## 1.0.3 — Vixen model integration (work in progress)

- Imported the complete original Vixen Blockbench project and preserved it as the canonical model source.
- Added the original Rebecca orange/red base and sleeping textures.
- Generated GeckoLib geometry from the original bone hierarchy, pivots, cube bounds, per-face UV mappings and element rotations.
- Preserved the original hidden Target helper bone for animation while excluding its helper cube from rendering.
- Converted all 43 Blockbench animation clips and 672 keyframes into GeckoLib resources.
- Replaced the hand-built LumiFox model with a GeckoLib entity model and renderer.
- Added GeckoLib 4.9.6 as a required NeoForge 1.21.1 dependency.
- Ported Vixen's tail follow/wag physics from Figura Lua to Java and connected the original Actual/Target bones.
- Connected locomotion clips for idle, forward/backward walking, running, jumps, climbing, swimming, crouching, gliding and sleeping.
- Added server-triggered source actions, including wag, sitting, attacks, eating/drinking and hand poses; empty-hand interaction triggers a wag.
- Added upstream attribution and the CC BY-SA 4.0 / MIT license texts.

The original Figura scripts are retained as reference and are not executed by NeoForge. In-game visual verification and tuning of the imported geometry, UV orientation and tail motion remain necessary.

## 1.0.2 — Anthropomorphic model rework

- Reworked LumiFox's humanoid silhouette with adjusted shoulders, waist, arms and legs.
- Replaced the rigid two-piece tail with a three-link articulated tail attached at the lower back.
- Added distributed tail sway during idle and walking.
- Added subtle idle movement to both ears.
- Added a 64×64 fur texture atlas with warm orange-brown shading and cream accents.

## 1.0.1

- Initial published build.
