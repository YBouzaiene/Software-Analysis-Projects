package de.uni_passau.fim.se2.sa.readability.features;

import com.github.javaparser.ParseException;
import com.github.javaparser.ast.body.BodyDeclaration;
import de.uni_passau.fim.se2.sa.readability.utils.CyclomaticComplexityVisitor;
import static de.uni_passau.fim.se2.sa.readability.utils.Parser.parseJavaSnippet;

public class CyclomaticComplexityFeature extends FeatureMetric {

    /**
     * Computes McCabe's Cyclomatic Complexity metric for the given code snippet.
     * Counts branching statements including:
     * - if, while, for, foreach, do-while statements
     * - catch clauses
     * - conditional expressions (ternary operator)
     * - logical short circuit operators (&&, ||)
     * - case labels in switch statements (excluding default)
     *
     * @param codeSnippet The Java code to analyze
     * @return The cyclomatic complexity value, or 0 if parsing fails
     */
    @Override
    public double computeMetric(String codeSnippet) {
        try {
            BodyDeclaration<?> parsedCode = parseJavaSnippet(codeSnippet);

            CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
            if (parsedCode != null) {
                parsedCode.accept(visitor, null);
            }

            return visitor.getComplexity();
            
        } catch (ParseException e) {
            System.err.println("Failed to calculate cyclomatic complexity: " + e.getMessage());
            return 0.0;
        }
    }

    @Override
    public String getIdentifier() {
        return "CyclomaticComplexity";
    }
}