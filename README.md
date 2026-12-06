# Blockwright

A multiblock structure library for Minecraft 26.3 on **Fabric** and **NeoForge**.

Status: early scaffold. Pattern definition and rotation-aware matching work; in-world
build previews and JEI/EMI integration are not written yet.

## Usage

```java
MultiblockPattern furnace = MultiblockPattern.builder()
        .layer("BBB",
               "BBB",
               "BCB")          // bottom layer, controller in the front wall
        .layer("BBB",
               "B B",          // ' ' is ignored
               "BBB")
        .where('B', BlockMatcher.block(Blocks.BRICKS))
        .controller('C', BlockMatcher.block(MyBlocks.CONTROLLER))
        .build();

Optional<MultiblockMatch> match = furnace.match(level, controllerPos);
```

Layers are listed bottom to top; rows run north to south; characters run west to east.
`match` tries all four horizontal rotations around the controller.

## Project layout

| Folder        | Contents                                                              |
|---------------|-----------------------------------------------------------------------|
| `common/`     | The API. Vanilla Minecraft classes only, shared by both loaders.      |
| `fabric/`     | Fabric entry point and platform glue.                                 |
| `neoforge/`   | NeoForge entry point and platform glue.                               |
| `build-logic/`| Shared Gradle conventions (jar naming, resource expansion, publishing).|

Loader-specific behaviour is reached from common code through `PlatformHelper`, which
each loader implements and registers in `META-INF/services`.

## Building

Needs no local setup beyond a JDK 17+ to start the Gradle wrapper; Gradle downloads
Java 25 itself if it is missing.

```bash
./gradlew build
```

Jars land in `fabric/build/libs/` and `neoforge/build/libs/`.

```bash
./gradlew :fabric:runClient
```

```bash
./gradlew :neoforge:runClient
```

## Updating to a new Minecraft version

All versions live in `gradle.properties`: `minecraft_version`, `minecraft_version_range`,
`neo_form_version`, `fabric_version`, `fabric_loader_version`, `neoforge_version`.
Plugin versions (Loom, ModDevGradle) are in the root `build.gradle`.

## Credits

Build setup is based on the CC0 [MultiLoader-Template](https://github.com/jaredlll08/MultiLoader-Template).

## License

MIT
