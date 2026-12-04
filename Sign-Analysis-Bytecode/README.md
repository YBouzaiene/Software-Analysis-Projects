# sign-analysis-bytecode

A static sign analysis tool for Java bytecode using abstract interpretation. Detects definite and potential division-by-zero errors and negative array indices by abstracting integer values into a sign lattice and running a dataflow analysis over JVM instructions via the ASM framework.

---

## What it does

The tool performs **sign abstract interpretation** on compiled Java `.class` files. For each integer-valued variable, it tracks whether it is definitely negative, zero, positive, or some combination, and uses that information to flag unsafe operations:

| Result | Meaning |
|---|---|
| `ERROR: Division by Zero` | The divisor is definitively zero |
| `WARNING: Division by Zero` | The divisor might be zero |
| `ERROR: Negative Array Index` | The index is definitively negative |
| `WARNING: Negative Array Index` | The index might be negative |

---

## Architecture

```
SignAnalysisMain         CLI entrypoint (picocli), parses -c and -m flags
SignAnalysisImpl         Orchestrates the analysis: loads class, locates method, runs analyzer
SignInterpreter          ASM Interpreter<SignValue>; dispatches opcodes to transfer relation
SignTransferRelation     Defines abstract arithmetic (ADD, SUB, MUL, DIV, NEG) over SignValue
SignValue                Enum of 9 abstract sign elements (BOTTOM, MINUS, ZERO, PLUS, TOP, …)
SignLattice              Lattice helpers: join, isLessOrEqual, top, bottom
AnalysisResult           Enum of result types reported per source line
```

The analysis pipeline:

1. Load the target class with ASM `ClassReader` → `ClassNode`
2. Build a `methodMap` to support limited interprocedural constant propagation
3. Instantiate `SignInterpreter` and run ASM `Analyzer<SignValue>` on the target `MethodNode`
4. Pair each `AbstractInsnNode` with its abstract `Frame<SignValue>`
5. Scan instruction/frame pairs: at `IDIV`, `LDIV`, `NEWARRAY`, `ANEWARRAY`, inspect the relevant stack slot and classify the result
6. Return a `SortedSetMultimap<Integer, AnalysisResult>` (line number → findings)

---

## Abstract domain

`SignValue` is a nine-element enum forming a lattice over sign sets:

```
          TOP
        /  |  \
  PLUS_MINUS  ZERO_PLUS  ZERO_MINUS
    /    \   /    \   /    \
  PLUS   ZERO   MINUS
        \  |  /
         BOTTOM
```

The `join` operation computes the least upper bound. Transfer functions in `SignTransferRelation` implement precise rules where possible and safely overapproximate to `TOP` in compound cases.

---

## Interprocedural support

`SignInterpreter` provides limited interprocedural constant propagation. When it encounters a call instruction, it looks up the callee in the `methodMap` and inspects its body. If the callee unconditionally returns a constant (e.g. `ICONST_0` → `IRETURN`), the call site is resolved to the corresponding `SignValue`. It also follows one level of indirection (e.g. `getValueIndirect()` → `getZero()` → `0`).

This is not a full interprocedural analysis — callees with branching or complex control flow are not resolved.

---

## Build and run

**Requirements:** Java 11+, Maven 3.6+

**Build:**
```bash
mvn -q -DskipTests=false package
```

**Run (Linux/macOS):**
```bash
java -cp "target/classes:target/*" \
  de.uni_passau.fim.se2.sa.sign.SignAnalysisMain \
  -c de.uni_passau.fim.se2.sa.examples.PublicFunctional \
  -m "loop0:()V"
```

**Run (Windows PowerShell):**
```powershell
java -cp "target\classes;target\*" `
  de.uni_passau.fim.se2.sa.sign.SignAnalysisMain `
  -c de.uni_passau.fim.se2.sa.examples.PublicFunctional `
  -m "loop0:()V"
```

The method argument uses the format `methodName:descriptor`, e.g. `loop0:()V` or `divide:(II)I`.

**Run tests:**
```bash
mvn test
```

---

## Example outputs

| Method | Expected output |
|---|---|
| `loop0:()V` | `Line 59: WARNING: Division by Zero detected` |
| `divZeroCall:()I` | `Line N: ERROR: Division by Zero detected` |
| `divZeroIndirectCall:()I` | `Line N: ERROR: Division by Zero detected` |
| `twoErrors:()V` | Two findings on one line: division by zero + negative array index |

Exact expected outputs are in the `expected-results/` directory and are verified by the JUnit test harness.

---

## Limitations

- **Overapproximation:** Some compound arithmetic cases (e.g. subtraction of two `PLUS` values) conservatively return `TOP` rather than a precise sign. This avoids false negatives at the cost of extra warnings.
- **Interprocedural depth:** Only trivial constant-returning callees are resolved. Complex callee control flow is not modelled.
- **Integers only:** The analysis covers `int`-typed values. It does not model heap shapes, object fields, aliasing, or floating-point values.
- **Ordinal-based lattice:** `SignValue` uses bitwise ordinal arithmetic for `join`. The correctness of this depends on the declaration order of enum constants — a known fragility that a production implementation would replace with an explicit lattice representation.

---

## Dependencies

| Library | Purpose |
|---|---|
| [ASM](https://asm.ow2.io/) | Bytecode reading, tree model, analysis framework |
| [Guava](https://github.com/google/guava) | `SortedSetMultimap` for results |
| [picocli](https://picocli.info/) | CLI argument parsing |
| JUnit 5 | Testing |