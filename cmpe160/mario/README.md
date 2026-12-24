# Mario — 2D Platformer

An educational Java platform-game project using `StdDraw`. Its object-oriented structure separates game state, player movement, level definitions, enemies and the environment.

## Features

- Horizontal movement, jumping, gravity, obstacle collision resolution and respawning.
- Four levels, moving enemies, coin collection, exit pipes and portal teleportation.
- Camera mode, HUD, restart logic and a bonus block with star power in the custom level.
- Map geometry and collectible locations loaded from plain-text data files.

## Architecture

| Source | Responsibility |
| --- | --- |
| `Main.java` | Entry point, data loading and level initialization |
| `Game.java` | Game loop, physics, level progression and HUD |
| `Mario.java` | Player state, movement, collision interaction and rendering |
| `Map.java` | Environment geometry, portals and collectibles |
| `Enemy.java` | Moving enemy entity |
| `Level.java` | Per-level data and objectives |

The `data/` directory contains level data; `assets/` contains the original sprites. The optional rendered diagrams in `misc/` document the class structure.

## Controls

- **A / D:** move left/right; **W:** jump.
- **S:** portal interaction when available.
- **C:** toggle camera mode; **R:** restart.
- **Space:** progress through applicable menus.

## Build and run

Requires a Java JDK and the course-compatible, default-package `StdDraw` library. The original IntelliJ project referred to `stdlib.jar` on a local computer; it is not included in the supplied archive.

Place that JAR at `lib/stdlib.jar` inside this project (or adapt the classpath to its location). From the project directory on macOS/Linux:

```bash
mkdir -p build
javac -cp lib/stdlib.jar -d build src/*.java
java -cp "build:lib/stdlib.jar" Main
```

Alternatively, open the project folder in IntelliJ IDEA, mark `src/` as a Sources Root, add the JAR as a module dependency, and set the working directory to this project folder. The working directory matters because asset and map files use relative paths.
