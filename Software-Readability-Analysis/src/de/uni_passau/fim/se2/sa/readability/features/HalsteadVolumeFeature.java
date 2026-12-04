package de.uni_passau.fim.se2.sa.readability.features;

import com.github.javaparser.ParseException;
import com.github.javaparser.ast.body.BodyDeclaration;
import de.uni_passau.fim.se2.sa.readability.utils.OperandVisitor;
import de.uni_passau.fim.se2.sa.readability.utils.OperatorVisitor;
import static de.uni_passau.fim.se2.sa.readability.utils.Parser.parseJavaSnippet;

public class HalsteadVolumeFeature extends FeatureMetric {
    /**
     * Computes Halstead Volume using:
     * - Total operators (N1) and unique operators (n1)
     * - Total operands (N2) and unique operands (n2)
     * Formula: Volume = N * log2(n) where N = N1 + N2 and n = n1 + n2
     */
    @Override
    public double computeMetric(String codeSnippet) {
        try {
             if (codeSnippet == null) return 0.0;
            // Parse code
            BodyDeclaration<?> parsedCode = parseJavaSnippet(codeSnippet);
            
            // Count operators
            OperatorVisitor operatorVisitor = new OperatorVisitor();
            parsedCode.accept(operatorVisitor, null);
            var operators = operatorVisitor.getOperatorsPerMethod();
            
            // Count operands
            OperandVisitor operandVisitor = new OperandVisitor();
            parsedCode.accept(operandVisitor, null);
            var operands = operandVisitor.getOperandsPerMethod();
            
            // Calculate totals
            int N1 = sum(operators.values());    // Total operators
            int N2 = sum(operands.values());     // Total operands
            int n1 = operators.size();           // Unique operators
            int n2 = operands.size();            // Unique operands
            
            // Calculate program length and vocabulary
            int N = N1 + N2;    // Program length
            int n = n1 + n2;    // Vocabulary size
            
            if (N == 0 || n == 0) return 0.0;
            
            // Calculate Halstead Volume
            return N * (Math.log(n) / Math.log(2));
            
        } catch (ParseException e) {
            System.err.println("Parsing failed: " + e.getMessage());
            return 0.0;
        }
    }

    private int sum(Iterable<Integer> numbers) {
        int total = 0;
        for (int num : numbers) {
            total += num;
        }
        return total;
    }

    @Override
    public String getIdentifier() {
        return "HalsteadVolume";
    }
}
