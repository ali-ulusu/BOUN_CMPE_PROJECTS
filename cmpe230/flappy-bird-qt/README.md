# Flappy Bird with Qt — C++17 GUI Programming

An educational side-scrolling game implemented using **C++17 and Qt 6 Widgets**. The project applies event-driven programming, object-oriented design, graphical rendering and simple game physics.

## Features

- Four game states: Ready, Playing, Paused and Game Over.
- Flap input through keyboard or mouse, per-tick gravity and animated bird wings.
- Scrolling background, ground and randomly positioned pipe pairs.
- Collision detection through bird and pipe hitboxes.
- Pass-through scoring, session best score and medal thresholds.
- One QTimer-driven update loop, QWidget painting and embedded image resources.

## Source layout

| File | Responsibility |
| --- | --- |
| `src/main.cpp` | Launches QApplication and MainWindow |
| `src/mainwindow.h/.cpp` | Fixed-size game window and widget ownership |
| `src/gamewidget.h/.cpp` | Game state, timer, input handling, physics, collisions, scoring and rendering |
| `src/pipepair.h` | Pipe pair geometry and scoring state |
| `src/constants.h` | Tunable physics, geometry and scoring constants, with compile-time checks |
| `resources.qrc`, `assets/` | Original images bundled into the executable using the Qt resource system |
| `CMakeLists.txt` | C++17 build configuration and Qt Widgets dependency |
| `scripts/verify_build.sh` | Original build verification script |

## Controls

| Input | Action |
| --- | --- |
| Space, Up Arrow, W, left mouse click | Flap; the first flap starts the game |
| P | Pause/resume |
| R | Restart in any state |

## Build and run

Requires a C++17-compatible compiler, CMake 3.21 or later and Qt 6 with the Widgets component. Make sure CMake can locate the Qt installation; if necessary, supply `-DCMAKE_PREFIX_PATH=/path/to/Qt/6.x.x/macos` (adjust the path for your platform).

```bash
cmake -S . -B build
cmake --build build
./build/flappybird
```

Alternatively, use the original build script:

```bash
./scripts/verify_build.sh
```

The supplied report describes manual and automated tests of rendering, input, scoring, restart behavior and timer management. The external test programs used in that report were not included in the upload. This packaging environment did not have CMake or Qt 6 installed, so the build and GUI could not be independently rerun here.
