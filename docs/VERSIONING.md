# Version and artifact naming

QCloudy_Addition separates the core mod version, Minecraft target, release channel, and Alpha iteration. Every artifact handoff must state and verify both the channel and complete version string.

## Channel selection

- Use Beta or Release only when the user explicitly requests that channel for the current output.
- If neither Beta nor Release is explicitly requested, the output is Alpha. Do not inherit the previous task's channel.
- Alpha is unpublished and delivers Minecraft 26.3 only by default. Only an explicitly requested Beta or Release is delivered for both Minecraft 26.2 and 26.3.
- Every new Alpha artifact handoff increments `alpha_iteration` exactly once before building. Never reuse the previous handoff's Alpha number, even when the new output is only a corrected rebuild.
- Beta is a public test channel but is not a stable-update candidate. Release is the stable channel tracked by the in-game updater.

This Release delivers **0.3.13+26.2** and **0.3.13+26.3**. Both builds embed stable sequence 3. The previous Alpha counter stays at 17 and is ignored for Release builds.

## Alpha iteration reset

The Alpha counter belongs to the current core-version cycle; it is not a lifetime counter. Whenever the leading/core version iterates for the next Beta or Release cycle, Alpha restarts at `alpha1`, then advances to `alpha2`, `alpha3`, and so on until the next core-version iteration.

Project numbering examples supplied by the project owner:

- Beta update: `0.3.9` → `0.3.10`; the corresponding development cycle starts at `0.3.10-alpha1`.
- Release update: `0.3.9` → `0.4.9`; the corresponding development cycle starts at `0.4.9-alpha1`.

## Artifact format

- Alpha: `QCloudy_Addition-0.3.13-alpha17+26.3.jar`.
- Beta: `QCloudy_Addition-0.3.11+26.3-Beta.jar` or `QCloudy_Addition-0.3.11+26.2-Beta.jar`.
- Release: `QCloudy_Addition-0.3.13+26.2-Release.jar` and `QCloudy_Addition-0.3.13+26.3-Release.jar`.
- Sources use the same version with `-sources` immediately before `.jar`.

## Build properties

`gradle.properties` is the single source of truth for the current output:

```properties
minecraft_version=26.3
release_channel=Release
mod_version=0.3.13
alpha_iteration=17
release_baseline_sequence=3
```

`release_channel` accepts only `Alpha`, `Beta`, or `Release`. `alpha_iteration` is required only by Alpha builds and is ignored in Beta and Release artifact names.

Fabric metadata uses version-comparison-friendly forms:

- Alpha: `0.3.13-alpha17+26.3`
- Beta: `0.3.11-beta+26.3` or `0.3.11-beta+26.2`
- Release: `0.3.13+26.2` and `0.3.13+26.3`

The Gradle build constructs both the artifact name and metadata version from these properties. Do not rename a built JAR manually.
