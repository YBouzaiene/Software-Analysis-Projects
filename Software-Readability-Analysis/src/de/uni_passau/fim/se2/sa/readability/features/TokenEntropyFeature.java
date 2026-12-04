package de.uni_passau.fim.se2.sa.readability.features;

import static de.uni_passau.fim.se2.sa.readability.utils.Parser.parseJavaSnippet;

import com.github.javaparser.ParseException;
import com.github.javaparser.JavaToken;
import java.util.Map;
import java.util.HashMap;
import java.util.List;

public class TokenEntropyFeature extends FeatureMetric {

    /**
     * Computes the entropy metric based on the tokens of the given code snippet.
     * Since we are interested in the readability of code as perceived by a human, tokens also include whitespaces and the like.
     *
     * @return token entropy of the given code snippet.
     */
    @Override
    public double computeMetric(String codeSnippet) {
        try {
             if (codeSnippet == null) return 0.0;
            var parsedSourceCode = parseJavaSnippet(codeSnippet);
            var availableTokens = parsedSourceCode.getTokenRange();
            if (availableTokens.isEmpty()) return 0.0;
            
            List<JavaToken> tokenCollection = new java.util.ArrayList<>();
            for (JavaToken currentToken : availableTokens.get()) {
                tokenCollection.add(currentToken);
            }

            if (tokenCollection.isEmpty()) {
                return 0.0;
            }

            Map<String, Integer> tokenFrequencies = new HashMap<>();
            for (var currentToken : tokenCollection) {
                String key= currentToken.getText();
                int value= tokenFrequencies.getOrDefault(currentToken.getText(), 0);
                tokenFrequencies.put(key, value + 1);
            }
            
            int totalTokenCount = tokenCollection.size();
            double entropyValue = 0.0;
            for (int frequency : tokenFrequencies.values()) {
                double probability = (double) frequency / totalTokenCount;
                entropyValue -= probability * (Math.log(probability) / Math.log(2));
            }
            return entropyValue;
            
        } catch (ParseException e) {
            // Handle parsing errors gracefully
            System.err.println("Failed to parse code snippet for entropy calculation: " + e.getMessage());
            return 0.0;
        }
    }

    @Override
    public String getIdentifier() {
        return "TokenEntropy";
    }
    
}
