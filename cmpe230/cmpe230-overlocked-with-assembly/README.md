# Overlocked with Assembly — Kitchen Scheduling Simulation

A discrete-time restaurant kitchen simulation written in **x86-64 GNU assembly** using AT&T syntax. The original coursework project is named `overclocked`; its directory has been named Overlocked with Assembly for this portfolio, while the source filename and executable name remain unchanged.

## Simulation

Three stations — **Prep → Cook → Plate** — process orders concurrently, one unit of work per available station per tick. Orders may arrive at different times, skip stations with zero work, or wait between required stations.

Each station independently follows a scheduling rule:

- **FIRST:** process in arrival order and finish the selected order.
- **QUICK:** prioritize the order with the smallest remaining work.
- **TURNS-q:** rotate eligible orders after a fixed quantum of processing ticks.

The program reads a line containing the three policies and order descriptions. It prints each station's timeline followed by the serving time for each order.

## Implementation

- `src/overclocked.s` is a standalone assembly program with `_start` as entry point.
- Input is read and parsed through registers and memory buffers, without the C standard library.
- Fixed-size memory tables track arrival times, remaining work, station positions, queue tickets, selected orders and serve times.
- A tick loop updates queues, selects orders, records work, handles transitions and advances time.
- Linux `read`, `write` and `exit` system calls provide I/O and termination.

## Build and run

**Requires Linux x86-64** with GNU assembler (`as`), linker (`ld`) and Make. Python 3 is necessary for the grader. On an Apple Silicon Mac, use an appropriate x86-64 Linux VM, container with compatible execution support, or university Linux machine; native macOS assembly/linking is not compatible with the Linux syscall interface used here.

```bash
make
./overclocked < test-cases/input_00.txt
make grade
```

The complete set of 10 supplied input/output test pairs and the original checker/grader are included. All ten cases received full scores in the packaging environment (Linux x86-64). Generated binaries, object files and local grader outputs are excluded. The original course-specific nested GitHub Actions workflow is omitted because the project is now a subdirectory within a multi-project repository.

```bash
make testcases
make clean
```
