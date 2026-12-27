# software-readability-analysis

Predicts whether Java code snippets are readable: it computes code metrics per snippet and evaluates a Weka logistic regression against human ratings.

## What it does

1. **Preprocess:** reads every `.jsnp` snippet in a directory, computes the selected metrics and writes a CSV. A snippet is labelled `Y` (readable) if its mean human rating is at least 3.6, otherwise `N`.
2. **Classify:** trains a logistic regression on that CSV, evaluates it with 10-fold cross-validation (seed 1) and prints accuracy, area under the ROC curve and F-score.

| Metric | Flag |
|---|---|
| Number of lines | `LINES` |
| Token entropy | `TOKEN_ENTROPY` |
| Halstead volume | `H_VOLUME` |
| Cyclomatic complexity | `CYCLOMATIC_COMPLEXITY` |

## Build, test and run

Requires JDK 21 and Maven.

```bash
mvn clean package
mvn test

java -jar target/Readability-Analysis-1.0.jar preprocess \
  -s resources/snippets -g resources/truth_scores.csv -t target/features.csv \
  LINES TOKEN_ENTROPY H_VOLUME CYCLOMATIC_COMPLEXITY

java -jar target/Readability-Analysis-1.0.jar classify -d target/features.csv
```

## Layout

```text
src/                         features, preprocessing, classification, command line
test/                        JUnit tests
resources/snippets/          200 Java snippets
resources/truth_scores.csv   human ratings, one row per rater, one column per snippet
```
