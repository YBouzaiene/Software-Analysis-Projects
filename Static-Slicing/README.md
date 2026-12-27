# static-slicing

A static program slicer for compiled Java bytecode. Given a class, method, source line, and variable, it computes a backward slice — the subset of program statements that can affect the value of that variable at that point — by building a program dependence graph from control-flow and data-flow analysis.

---

## How it works

The slicer constructs three intermediate graphs and combines them into a program dependence graph (PDG), then performs a backward reachability query from the slicing criterion:

```
Bytecode (ASM)
      │
      ▼
Control-Flow Graph (CFG)
      │
      ├──▶ Control-Dependence Graph (CDG)
      │
      └──▶ Data-Dependence Graph (DDG)
                  │
                  ▼
         Program Dependence Graph (PDG)
                  │
                  ▼
     Backward slice from (line, variable)
```

The output can be expressed as source line numbers, raw bytecode instructions, or an XML document for further processing.

---

## Repository structure

```
src/                  Core analysis — CFG, CDG, DDG, PDG, slicer, output formatters
test/                 Unit tests for graph construction, coverage, and output layers
expected-results/     Reference outputs for regression testing
target/               Maven build outputs (generated, not committed)
```

---

## Requirements

- Java 21
- Maven 3.x

---

## Build and run

**Build:**
```bash
mvn clean package
```

**Test:**
```bash
mvn test
```

**Run:**
```bash
java -jar target/slicer.jar \
  -c <fully.qualified.ClassName> \
  -m <methodName>:<descriptor> \
  -v <variable> \
  -l <lineNumber> \
  [-x] \
  [-s <path/to/Source.java>] \
  [-t <output-file>]
```

**Example:**
```bash
java -jar target/slicer.jar \
  -c com.example.Fibonacci \
  -m compute:(I)I \
  -v result \
  -l 14
```

| Flag | Description |
|---|---|
| `-c` | Fully qualified class name |
| `-m` | Method in `name:descriptor` format, e.g. `loop:(I)V` |
| `-v` | Variable name at the slicing criterion |
| `-l` | Source line number of the slicing criterion |
| `-x`, `--xmlfile` | Emit the result as XML |
| `-s`, `--sourcefile` | Path to the `.java` source file (prints source lines) |
| `-t`, `--targetfile` | Write the result to a file instead of stdout |

The entry point class is `de.uni_passau.fim.se2.sa.slicing.SlicerMain`.

---

## Output formats

**Source lines** (when `-s` is given): prints the line numbers of statements in the slice.

**Bytecode** (default): prints the bytecode instructions belonging to the slice.

**XML** (`-x`): structured output suitable for tooling or automated comparison against `expected-results/`.

---

## Scope and limitations

- Works on any compiled Java `.class` file — no source code required for bytecode or XML output.
- Analysis is purely static; it does not execute the program or track runtime values.
- Dynamic slicing (`-d`) is not implemented: the instrumentation agent exists, but test execution and graph simplification are missing.
- Interprocedural analysis is not supported — slicing is performed within a single method.
