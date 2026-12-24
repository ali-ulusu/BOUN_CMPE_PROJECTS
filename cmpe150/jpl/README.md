# JPL — Compiler and Executor

A two-stage implementation of a small educational programming language, written in Python. The program separates compilation (syntax/type checking and intermediate representation) from execution (evaluating expressions and writing results).

## Implementation

- Tokenizes language statements, validates number and string formats, and classifies identifiers, keywords and operators.
- Uses a symbol table to manage declarations and types, with recursive expression parsing and operator handling.
- Serializes an intermediate declaration/assignment/print representation and executes it using a variable-value memory.
- Reports compile-time and runtime errors with source line information where implemented.

## Files

- `hw5.py` — main compiler and executor.
- `function structures/` — original standalone exploratory functions and parsing helpers.
- `tester.py`, `exec.py` — original batch-testing scripts.
- `inputs/`, `outputs/`, `errors/` — 30 selected input cases and their available archived records: 25 have both an output and an error record; five have compile-error records only.

## Running

Requires Python 3 (standard library only). From this directory:

```bash
mkdir -p objs run-output
python3 hw5.py -compile inputs/input-5.txt objs/obj-5.obj
python3 hw5.py -execute objs/obj-5.obj run-output/output-5.txt
```

The sample illustrates the command-line interface. It may raise an error while executing. The archived `outputs/` are historical outputs, potentially partial, not verified expected results. Refer to the corresponding `errors/err-N.txt`.

The original batch scripts assume all 159 numbered inputs exist, and `exec.py` refers to `hw5ahmet.py`, which was not supplied. With the curated subset, run individual cases as shown instead. Intermediate `.obj` files are generated locally and omitted from version control; only execute pickle files you compiled yourself from trusted input.
