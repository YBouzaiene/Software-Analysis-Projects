# Software Analysis

Three Java program-analysis tools: sign analysis of bytecode, backward program slicing and code readability classification.

[![Java 21](https://img.shields.io/badge/java-21-orange.svg)](Static-Slicing/pom.xml)
[![Build: Maven](https://img.shields.io/badge/build-maven-blue.svg)](Static-Slicing/pom.xml)

## What and why

Each tool answers a different question about Java code without relying on manual inspection: can this division fail, which statements affect this value, and is this snippet readable?

| Module | What it does | How |
| :--- | :--- | :--- |
| [Sign-Analysis-Bytecode](Sign-Analysis-Bytecode) | Reports possible and definite division by zero and negative array indices in compiled classes | Abstract interpretation over a sign lattice with ASM |
| [Static-Slicing](Static-Slicing) | Computes the backward slice of a variable at a line | Program dependence graph from control and data dependences |
| [Software-Readability-Analysis](Software-Readability-Analysis) | Classifies Java snippets as readable or not | Code metrics and Weka logistic regression with 10-fold cross-validation |

## What I implemented

**Sign analysis**
- A sign lattice (bottom, the signs -, 0, +, their unions and top, plus an uninitialised value) with join and ordering
- Transfer functions for negation, addition, subtraction, multiplication and division, plugged into ASM's dataflow analyser
- Reporting of definite errors and possible warnings per source line

**Program slicing**
- Post-dominator tree and control dependence graph
- Data dependence graph from a reaching-definitions fixed point
- Program dependence graph and backward slicing with a worklist

**Readability**
- Features: number of lines, token entropy, Halstead volume and cyclomatic complexity
- CSV preprocessing that labels snippets from human ratings
- Evaluation of a logistic regression with 10-fold cross-validation

## Architecture

```text
 .class file --> ASM --> sign interpreter ----------------> warnings per line
 .class file --> ASM --> CFG --> CDG + DDG --> PDG -------> slice (bytecode, lines or XML)
 snippets + ratings ---> metrics --> CSV --> logistic regression --> accuracy, AUC, F-score
```

## Build and test

Requires JDK 21 and Maven. Each module builds on its own.

```bash
git clone https://github.com/YBouzaiene/Software-Analysis-Projects.git
cd Software-Analysis-Projects/Sign-Analysis-Bytecode
mvn clean package
mvn test
```

Command-line options and examples are in the README of each module.

## Layout

```text
Sign-Analysis-Bytecode/          sources, tests, expected results
Static-Slicing/                  sources, tests, expected results, run.sh
Software-Readability-Analysis/   sources, tests, snippets and ratings
```

## Background

Built as part of a course at the University of Passau; the project skeleton and tests were provided by the course.
