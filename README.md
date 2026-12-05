# LumiFox

LumiFox is a NeoForge mod for Minecraft 1.21.1 that adds a friendly
anthropomorphic fox mob with ears, a muzzle, a white chest, and a swaying tail.

## Running from source

- Use Java 21.
- Run `./gradlew runClient` to launch a development client.
- Run `./gradlew build` to create the mod jar in `build/libs`.
- Find the LumiFox spawn egg in the **Spawn Eggs** creative tab, or use
  `/summon lumifox:lumi_fox`.

The LumiFox wanders, looks at nearby players, and flees when attacked. It does
not spawn naturally in this starter version.

## GitHub builds and releases

Every push to `main` and pull request targeting `main` runs the build workflow.
To publish a release, set `mod_version` in `gradle.properties`, commit the
change, then push a matching version tag such as `v1.0.1`. GitHub builds the mod
and publishes the JAR with automatically generated release notes.
