# Real Estate System

A command-driven property listing and search system implemented in Java, with custom data structures to manage active properties, listing history, ranked searches and purchases.

## Functionality

- Add, remove and update listings, with unique and retired listing identifiers.
- Search by budget and minimum floor area using four priority groups, with deterministic ordering.
- Store search sessions and reject purchases of removed or subsequently updated listings using version snapshots.
- Count active properties and calculate the total price of matching listings.

## Data structures

- `Catalog` / `AVLNode`: self-balancing binary search tree ordered by ascending price, descending size and listing order. Insert/delete operations rebalance through rotations; searches traverse and prune by price.
- `HouseTable`, `SessionTable`, `Hashing`: custom hash-table implementations supporting lookup and session management.
- `RealEstateSystem`, `SearchSession`, `House`: command handling and domain state.
- `CommandReader`, `Output`, `Main`: input parsing and buffered file output.

## Build and run

Requires a Java JDK. From this project directory:

```bash
mkdir -p build run-output
javac -d build src/*.java
java -cp build Main input/demo.txt run-output/demo.txt
diff -u output/demo.txt run-output/demo.txt
```

The two command-line arguments are the input and output file paths. Additional selected pairs are `input/input1.txt` ↔ `output/output1.txt` and `input/input2.txt` ↔ `output/output2.txt`. The largest original stress case and redundant generated actual-output files are omitted.
