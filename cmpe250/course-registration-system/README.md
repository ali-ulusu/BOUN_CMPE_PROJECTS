# Course Registration System

A Java implementation of a university registration simulation. It supports student and course records, prioritized enrollment and waiting lists, timetable constraints and weighted campus routing in a second execution phase.

## Functionality

- Add students and courses, apply for courses, drop registrations and query status.
- Check minimum GPA, time overlaps and, in Phase 2, whether consecutive classes can be reached on time.
- Maintain capacity-constrained enrollment and waiting lists, promoting or demoting applicants as priorities change.
- Report course occupancy, student registrations and campus route distances.

## Data structures and algorithms

| Component | Implementation |
| --- | --- |
| `StringHashTable` | Custom string-keyed hash table for records and graph nodes |
| `ApplicationHeap` | Indexed binary heaps, strongest-first waiting list and weakest-first enrollment |
| `DistanceHeap` | Indexed minimum heap for shortest-path computation |
| `CampusGraph` | Weighted undirected adjacency representation, BFS connected-component labeling, packed adjacency arrays, Dijkstra and bounded distance caching |
| `MergeSort` | Custom merge sort for ordered reports |
| `Student`, `Course`, `Application`, `Main` | Domain objects, schedules, priorities and command processing |

## Build and run

Requires a Java JDK. Run from this project directory:

```bash
mkdir -p build run-output
javac -d build src/*.java
```

### Phase 1 — registration without a campus graph

```bash
java -cp build Main 1 CMPE250_Project_2_New_Testcases-main/inputs/e1.txt run-output/e1.txt
diff -u CMPE250_Project_2_New_Testcases-main/outputs/e1_out.txt run-output/e1.txt
```

### Phase 2 — graph-aware registration

```bash
java -cp build Main 2 CMPE250_Project_2_New_Testcases-main/graphs/e10_graph.txt CMPE250_Project_2_New_Testcases-main/inputs/e10.txt run-output/e10.txt
diff -u CMPE250_Project_2_New_Testcases-main/outputs/e10_out.txt run-output/e10.txt
```

## Selected test cases

The original test directory structure and file names are retained. The sample set has 20 matched input/output pairs: easy `e1`–`e12` and medium `m1`–`m5`, `m10`–`m12`. Cases ending in 10–12 have their corresponding graph files and use Phase 2; the others use Phase 1. The remaining medium and hard stress cases and redundant actual-output files are omitted.

The archived test records contain names, identifiers and GPA-like fields; confirm they are synthetic or otherwise approved for disclosure before publishing the repository.
