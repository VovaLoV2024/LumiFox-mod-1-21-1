# LumiFox

LumiFox is a NeoForge mod for Minecraft 1.21.1 that adds a friendly
anthropomorphic fox mob with ears, a muzzle, a white chest, and an articulated,
swaying tail.

## Running from source

- Use Java 21.
- Run `./gradlew runClient` to launch a development client.
- Run `./gradlew build` to create the mod jar in `build/libs`.
- Find the LumiFox spawn egg in the **Spawn Eggs** creative tab, or use
  `/summon lumifox:lumi_fox`.

The LumiFox wanders, looks at nearby players, and flees when attacked. It does
not spawn naturally in this starter version.

## GitHub builds and releases

Every pull request targeting `main` runs the build workflow and uploads a
test artifact to its workflow run.

Every push to `main` runs the release workflow. It reads `mod_version` from
`gradle.properties`, builds the mod, creates the matching `v<version>` tag
when needed, and publishes a GitHub Release with the JAR attached and generated
release notes. A matching version tag can also be pushed manually to publish
that version.

Before merging a new release, increment `mod_version` in
`gradle.properties`. Published releases are available on the repository's
**Releases** page.
