# software-readability-analysis

A tool for automated software readability analysis using LLM-based scoring. Given a set of Java code snippets, it queries a large language model to predict a human-like readability score per snippet, then evaluates those predictions against ground-truth scores collected from human annotators.

---

## What it does

1. **Scores snippets** — feeds each code snippet to an LLM and collects a predicted readability score
2. **Evaluates predictions** — compares predicted scores against `truth_scores.csv` using standard regression metrics
3. **Produces reports** — outputs CSV artifacts and coverage/pit reports for empirical validation

---

## Repository structure

```
src/                  Java source — core analysis, LLM client, classifiers, utils
test/                 Unit and integration tests
resources/
  truth_scores.csv    Ground-truth human readability scores per snippet
  snippets/           Code snippet inputs used by the analysis
LLM/                  Prompt files and notes for LLM-assisted scoring experiments
target/               Maven build outputs (generated, not committed)
```

---

## Build and run

**Requirements:** Java 11+, Maven 3.6+

**Build:**
```bash
mvn clean package
```

**Run tests:**
```bash
mvn test
```

**Run the analysis** (check `src/` for available `main()` entry points):
```bash
java -cp target/classes:target/* <MainClassName>
```

Generated evaluation artifacts (score CSVs, coverage reports, pit reports) appear under `target/` after a test or analysis run.

---

## Data format

**Input — `resources/truth_scores.csv`:**

| Column | Description |
|---|---|
| `snippet_id` | Unique identifier matching a file in `resources/snippets/` |
| `score` | Human-annotated readability score (higher = more readable) |

**Output:** A CSV with `snippet_id`, `predicted_score`, and optionally `error` (difference from ground truth), written to `target/` after each run.

---

## Evaluation

Predictions are evaluated against the ground-truth scores using standard regression metrics. Reports are generated under `target/` and can be used directly for empirical study write-ups.

---

## Limitations

- LLM scoring is non-deterministic — predictions may vary slightly between runs depending on model temperature settings
- Evaluation quality depends on the size and diversity of the annotated snippet dataset
- The tool currently targets Java snippets; other languages are not validated

