# Software Analysis

A collection of static and empirical program analysis tools implemented in Java. This repository consolidates three independent modules addressing bytecode abstract interpretation, program dependence graph slicing, and automated code readability assessment.

## Modules

| Module | Methodology | Scope & Output |
| :--- | :--- | :--- |
| [Sign-Analysis-Bytecode](./Sign-Analysis-Bytecode) | Intraprocedural dataflow analysis via abstract interpretation over a 9-element sign lattice using the ASM bytecode framework. | Detects definite and potential division-by-zero errors and negative array indices in compiled .class files. |
| [Static-Slicing](./Static-Slicing) | Backward reachability analysis over a Program Dependence Graph (PDG) derived from Control-Flow (CFG), Control-Dependence (CDG), and Data-Dependence (DDG) graphs. | Computes static backward program slices for a given slicing criterion (line, variable) as source lines, bytecode instructions, or XML. |
| [Software-Readability-Analysis](./Software-Readability-Analysis) | Feature extraction (cyclomatic complexity, Halstead volume, token entropy) combined with LLM-based readability scoring and regression evaluation against human-annotated ground truth (truth_scores.csv). | Evaluates and benchmarks automated readability predictions across Java code snippets. |

## Technical Specifications

* **Language:** Java (JDK 11+ for Sign-Analysis-Bytecode and Software-Readability-Analysis; JDK 21 required for Static-Slicing)
* **Build System:** Apache Maven 3.6+
* **Core Libraries:** OW2 ASM, Guava, Picocli, JUnit 5

## Build and Verification

Each module is self-contained with its own Maven configuration (pom.xml), test suite, and technical documentation.

    git clone [https://github.com/YBouzaiene/Software-Analysis-Projects.git](https://github.com/YBouzaiene/Software-Analysis-Projects.git)
    cd Software-Analysis-Projects
    cd Sign-Analysis-Bytecode
    mvn clean test

Refer to the README.md inside each module directory for CLI parameters, formal domain definitions, and execution examples.
