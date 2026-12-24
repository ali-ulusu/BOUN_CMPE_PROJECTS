# Interceptor — Space Arcade Shooter

A Java/StdDraw coursework project in which a player controls a spacecraft, avoids enemy projectiles and destroys alien ships. It includes both the standard game and an expanded bonus implementation.

## Features

- Main-menu calibration for frame rate and aircraft speed.
- Player controls, shooting, horizontal enemy movement, collision detection, score and life tracking.
- Random enemy fire and health drops, explosion animations, pause and restart states.
- Bonus mode with orbiting enemies, a distinct aimed projectile and multi-hit enemies.

## Source layout

- `src/Main.java` — standard mode.
- `src/Bonus.java` — separate bonus entry point.
- `assets/` — original sprites and interface images.

## Controls

| Key | Action |
| --- | --- |
| Arrow keys | Move / navigate end-game menu |
| Space | Shoot |
| Enter | Start or select menu option |
| A / D | Adjust frame rate in the main menu |
| Q / E | Adjust spacecraft speed in the main menu |
| P | Pause or resume |

## Build and run

Requires a Java JDK and the course-compatible, default-package `StdDraw` library. The original IntelliJ project referred to `stdlib.jar` on a local computer; it is not included in the supplied archive.

Place that JAR at `lib/stdlib.jar` inside this project (or adapt the classpath to its location). From the project directory on macOS/Linux:

```bash
mkdir -p build
javac -cp lib/stdlib.jar -d build src/*.java
java -cp "build:lib/stdlib.jar" Main
```

Alternatively, open the project folder in IntelliJ IDEA, mark `src/` as a Sources Root, add the JAR as a module dependency, and set the working directory to this project folder. The working directory matters because asset and map files use relative paths.

For the bonus variant, launch:

```bash
java -cp "build:lib/stdlib.jar" Bonus
```

**Known portability issue:** the original bonus source references `assets/bonusEnemy2.png`, while the archive contains `assets/BonusEnemy2.png`. This may prevent that image from loading on case-sensitive filesystems. The source and asset names are unchanged.
