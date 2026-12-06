# Changelog

## 1.0.3 — Vixen model integration (work in progress)

- Imported the original Vixen Blockbench project and preserved it as the canonical model source.
- Added the original Rebecca orange/red base and sleeping textures.
- Generated GeckoLib geometry with the source bone hierarchy, pivots, cube UV faces and planar mesh details.
- Converted all 43 Blockbench animation clips into GeckoLib animation resources.
- Replaced the hand-built LumiFox model with a GeckoLib entity model and renderer.
- Added GeckoLib 4.9.6 as a required NeoForge 1.21.1 dependency.
- Added source attribution and the complete upstream CC BY-SA 4.0 and MIT license texts.

The current controller maps idle, walk, sprint, swim, crouch, jump and sleep states. More of the original action clips and the Figura tail-physics behavior still need to be connected to mob behavior.

## 1.0.2 — Anthropomorphic model rework

- Reworked LumiFox's humanoid silhouette with adjusted shoulders, waist, arms and legs.
- Replaced the rigid two-piece tail with a three-link articulated tail attached at the lower back.
- Added distributed tail sway during idle and walking.
- Added subtle idle movement to both ears.
- Added a 64×64 fur texture atlas with warm orange-brown shading and cream accents.

## 1.0.1

- Initial published build.
