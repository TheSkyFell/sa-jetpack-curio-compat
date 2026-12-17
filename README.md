# Create: Stuff 'N Additions Jetpack Curio Compat

A NeoForge 1.21.1 mod, made for the Create: Mint & Machine modpack. Mod ID: `sa_jetpack_curio_compat`.

Curios support for the jetpacks of Create: Stuff 'N Additions 2.1.5 (or later) and Create Stuff & Netherite Additions. It replaces Create SA Curios Jetpacks, which Stuff 'N Additions 2.1.5 broke.

- Every jetpack goes in the Curios Jetpack slot (1 slot): Stuff 'N Additions' copper, andesite, brass and netherite jetpacks, its Curios Jetpack (moved there from the Back slot), and the Netherite Jetpack.
- The copper, andesite, brass and netherite jetpacks fly from the Jetpack slot exactly as from the chest, and show on the player with their propellers. While the chest slot is empty they give their armour, toughness and knockback resistance (not their enchantments). With a jetpack in the chest slot, that one flies and shows instead.
- Adds a Curios Tank slot (2 slots) for Stuff 'N Additions tanks. From 2.1.5 the tanks refuel a jetpack in the chest or Jetpack slot themselves, from the inventory or any Curios slot.
- The Netherite Jetpack and Exoskeleton refuel from Stuff 'N Additions tanks.
- The Netherite Jetpack flies from the Curios Jetpack slot.
- With Accessories and the Accessories Compatibility Layer installed, the Jetpack and Tank slots become Accessories slots (Jetpack in the Chest group, Tank in the Leg group) and everything above works from there. The mod ships the Accessories slot files itself; without Accessories they're ignored.

**Settings:** none

Needs Curios and Create: Stuff 'N Additions 2.1.5 or later. Remove Create SA Curios Jetpacks: the game warns at startup while it's installed.

## Reporting a problem

Open an issue at [TheSkyFell/sa-jetpack-curio-compat/issues](https://github.com/TheSkyFell/sa-jetpack-curio-compat/issues/new/choose). The form asks for the mod and NeoForge versions and a link to the game log (`logs/latest.log`) or crash report.

## Building

```
./gradlew build
```

The jar lands in `build/libs/`. GitHub Actions builds every push; the latest jar and build log are pushed to the `ci-output` branch and attached to each run as an artifact.

Other mods' classes come from `stubs/`: compile-only stand-ins whose signatures are copied from the exact versions in the modpack. They are never packaged, and CI fails if a stub class ends up in the jar. If a mod this depends on changes its API, update the matching stub.

MIT-licensed (`LICENSE`). Moved here from [TheSkyFell/mint-machine-mods](https://github.com/TheSkyFell/mint-machine-mods), with its history.
