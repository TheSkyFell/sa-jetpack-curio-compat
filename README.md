# Create: Stuff 'N Additions Jetpack Curio Compat

A NeoForge 1.21.1 mod, made for the Create: Mint & Machine modpack. Mod ID: `sa_jetpack_curio_compat`.

- Adds a Curios Tank slot.
- Netherite Jetpack and Exoskeleton refuel from Stuff 'N Additions tanks.
- The Netherite Jetpack flies from the Curios Body slot.

**Settings:** none

## Reporting a problem

Open an issue at [TheSkyFell/sa-jetpack-curio-compat/issues](https://github.com/TheSkyFell/sa-jetpack-curio-compat/issues/new/choose). The form asks for the mod and NeoForge versions and a link to the game log (`logs/latest.log`) or crash report.

## Building

```
./gradlew build
```

The jar lands in `build/libs/`. GitHub Actions builds every push; the latest jar and build log are pushed to the `ci-output` branch and attached to each run as an artifact.

Other mods' classes come from `stubs/`: compile-only stand-ins whose signatures are copied from the exact versions in the modpack. They are never packaged, and CI fails if a stub class ends up in the jar. If a mod this depends on changes its API, update the matching stub.

MIT-licensed (`LICENSE`). Moved here from [TheSkyFell/mint-machine-mods](https://github.com/TheSkyFell/mint-machine-mods), with its history.
