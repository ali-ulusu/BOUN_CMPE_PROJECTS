# Bushell — In-Memory Unix-like Shell

A C coursework project implementing a small shell and hierarchical virtual file system entirely in memory. It processes commands from standard input and writes deterministic output without manipulating the host file system for its virtual file operations.

## Features

- Interactive prompt and current working directory.
- Absolute and relative path resolution, including `.` and `..`.
- Navigation and inspection commands: `pwd`, `cd`, `ls`, `tree`, `cat`, `du`.
- Mutation and content commands: `mkdir`, `touch`, `echo`, `rm`, `cp`, `mv`, `ln`.
- Regular files, directories, hard links and symbolic links; inode-style shared file content with reference counts.
- Quoted strings, escapes, and output redirection using `>` and `>>`.
- Modular command dispatch, dynamic memory cleanup and error handling.

## Source layout

| File | Responsibility |
| --- | --- |
| `src/main.c` | Command loop, dispatch, output capture and redirection |
| `src/parser.c` | Tokenization and quote/escape handling |
| `src/fs.c` | Virtual file-system nodes, path resolution and memory management |
| `src/commands.c` | Individual shell commands |
| `src/bushell.h` | Shared types and function declarations |
| `Makefile` | Compile, link, grade and clean targets |

## Build and run

Requires GCC and Make; Python 3 is needed for the supplied grader. From this directory:

```bash
make
./bushell
```

Try:

```text
mkdir docs
cd docs
echo "hello" > note.txt
cat note.txt
pwd
exit
```

## Tests

All three original input/output pairs and the original Python grader are included.

```bash
make grade
make clean
```

All three supplied test cases passed in the packaging environment (Linux x86-64). This verifies the included cases, not every possible edge case.
