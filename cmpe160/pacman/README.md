# Pac-Man — Maze Game and BFS Pathfinding

An educational Java/StdDraw maze-game project that applies object-oriented programming and graph traversal to player movement and enemy behavior.

## Features

- Grid-based movement, walls, pellets, score, collision handling and game-state transitions.
- A shared abstract `Enemy` class with three strategy-specific subclasses.
- Breadth-first search (BFS) to find shortest paths on the unweighted maze, retaining a parent map for reconstruction.
- A custom generic circular queue backed by a dynamically resized array.
- Map files loaded at runtime and a separate graphical renderer.

## Architecture

| Component | Purpose |
| --- | --- |
| `Game`, `Main` | Game logic, input, lifecycle and initialization |
| `Player`, `Position`, `MapData` | Player state, grid coordinates and maze data |
| `Enemy`, `Pinky`, `Inky`, `Blinky` | Shared enemy movement and different target-selection strategies |
| `BFSPathFinder`, `Queue` | Shortest-path calculation and queue ADT |
| `GameRenderer` | Graphical rendering using StdDraw |

Pinky targets the player directly, Inky alternates between chasing and random valid-neighbor selection, and Blinky targets the corner closest to the player.

## Controls

- **Space:** start; **arrow keys:** move.
- **P:** pause/resume; **R:** restart after a win or loss; **Q:** quit.

## Sample tests

`data/` contains the supplied maps. The four text files under `tests/` record example BFS queries and paths, including a no-path case. They are reference records, not an automated test runner.

## Build and run

Requires a Java JDK and the course-compatible, default-package `StdDraw` library. The original IntelliJ project referred to `stdlib.jar` on a local computer; it is not included in the supplied archive.

Place that JAR at `lib/stdlib.jar` inside this project (or adapt the classpath to its location). From the project directory on macOS/Linux:

```bash
mkdir -p build
javac -cp lib/stdlib.jar -d build src/*.java
java -cp "build:lib/stdlib.jar" Main
```

Alternatively, open the project folder in IntelliJ IDEA, mark `src/` as a Sources Root, add the JAR as a module dependency, and set the working directory to this project folder. The working directory matters because asset and map files use relative paths.
