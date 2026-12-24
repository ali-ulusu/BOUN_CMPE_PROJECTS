# CMPE 230 — Systems Programming

Coursework on systems programming across **C**, **x86-64 GNU assembly**, and **C++/Qt**. Projects explore memory management, pointers and data representation; low-level control flow, registers and system calls; and event-driven graphical programming.

## Projects

| Project | Description | Main concepts |
| --- | --- | --- |
| [Bushell](bushell/) | In-memory Unix-like shell and virtual file system | C structs, pointers, dynamic allocation, parsing, command dispatch, links and redirection |
| [Overlocked with Assembly](cmpe230-overlocked-with-assembly/) | Tick-based restaurant kitchen scheduling simulation | x86-64 assembly, register-level parsing, memory layout, Linux syscalls, scheduling algorithms |
| [Flappy Bird with Qt](flappy-bird-qt/) | Event-driven side-scrolling game | C++17, Qt Widgets, signals/slots, timers, painting, collision detection |

Each project has its own build instructions and dependencies. Bushell uses GCC and Make; the assembly program requires Linux x86-64 with GNU binutils; Flappy Bird uses CMake and Qt 6 Widgets. Build projects separately from their own directories.
