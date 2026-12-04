package de.uni_passau.fim.se2.sa.readability.utils;

import de.uni_passau.fim.se2.sa.readability.features.FeatureMetric;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Preprocess {

    /**
     * A value of 3.6 splits the Scalabrino Dataset into almost evenly balanced binary classes.
     */
    private static final double TRUTH_THRESHOLD = 3.6;

    /**
     * Traverses through each java snippet in the specified source directory and computes the specified list of feature metrics.
     * Each snippet is then saved together with its extracted feature values and the truth score as one row in the csv, resulting
     * in the scheme [File,NumberLines,TokenEntropy,HalsteadVolume,Truth].
     * <p>
     * The File column value corresponds to the respective file name.
     * All feature values are rounded to two decimal places.
     * The truth value corresponds to a String that is set to the value "Y" if the mean rater score of a given snippet is greater or equal
     * than the TRUTH_THRESHOLD. Otherwise, if the mean score is lower than the TRUTH_THRESHOLD the truth value String is set to "N".
     *
     * @param sourceDir      the directory containing java snippet (.jsnp) files.
     * @param truth          the ground truth csv file containing the human readability ratings of the code snippets.                       `
     * @param csv            the builder for the csv.
     * @param featureMetrics the list of specified features via the cli.
     * @throws IOException if the source directory or the truth file does not exist.
     */
    
    // This method was generated with the help of an AI language model (GitHub Copilot / ChatGPT).
    public static void collectCSVBody(Path sourceDir, File truth, StringBuilder csv, List<FeatureMetric> featureMetrics) throws IOException {
        // Step 1: Read the ground truth file into a map (filename -> mean score)
        Map<String, Double> fileToScore = new HashMap<>();
        try (Scanner truthScanner = new Scanner(truth)) {
            String header = truthScanner.nextLine();
            String[] snippetNames = header.split(",");
            
            // Read until we find the Mean row
            String line;
            while (truthScanner.hasNextLine()) {
                line = truthScanner.nextLine();
                if (line.startsWith("Mean")) {
                    String[] scores = line.split(",");
                    // Start from index 1 to skip "Mean" column
                    for (int i = 1; i < scores.length; i++) {
                        // Convert "Snippet1" to "1.jsnp"
                        String filename = snippetNames[i].replace("Snippet", "") + ".jsnp";
                        double score = Double.parseDouble(scores[i]);
                        fileToScore.put(filename, score);
                    }
                    break;
                }
            }
        }

        // Step 2: Get all .jsnp files and sort them numerically by filename
        File[] snippetFiles = sourceDir.toFile().listFiles((dir, name) -> name.endsWith(".jsnp"));
        if (snippetFiles == null) return;
        Arrays.sort(snippetFiles, Comparator.comparing(f -> {
            String base = f.getName().replace(".jsnp", "");
            try {
                return Integer.parseInt(base);
            } catch (NumberFormatException e) {
                return Integer.MAX_VALUE;
            }
        }));

        // Step 3: For each snippet, compute and append CSV row
        for (File snippetFile : snippetFiles) {
            String snippetName = snippetFile.getName();
            String snippetCode = java.nio.file.Files.readString(snippetFile.toPath());

            // File name
            csv.append(snippetName).append(",");

            // Output all metrics (rounded to 2 decimals)
            for (int i = 0; i < featureMetrics.size(); i++) {
                try {
                    double metricValue = featureMetrics.get(i).computeMetric(snippetCode);
                    csv.append(String.format("%.2f", metricValue)).append(",");
                } catch (IndexOutOfBoundsException e) {
                    // If a metric is missing, append 0.00
                    csv.append("0.00").append(",");
                }
            }

            // Truth value (Y/N)
            Double avgScore = fileToScore.get(snippetName);
            String truthLabel = (avgScore != null && avgScore >= TRUTH_THRESHOLD) ? "Y" : "N";
            csv.append(truthLabel).append("\n");
        }
    }
}
