package de.uni_passau.fim.se2.sa.readability.utils;

import weka.classifiers.Classifier;
import weka.classifiers.Evaluation;
import weka.classifiers.functions.Logistic;
import weka.core.Instances;
import weka.core.converters.CSVLoader;

import java.io.File;
import java.io.IOException;
import java.util.Random;

public class Classify {

    /**
     * Loads the {@link Instances} dataset by parsing the CSV file specified via the cli.
     *
     * @param data the CSV file to load.
     * @return the {@link Instances} dataset ready to be classified.
     * @throws IOException if the CSV file specified via the cli could not be loaded.
     */
    // This code was generated with the help of an AI language model (GitHub Copilot / ChatGPT).
    public static Instances loadDataset(File data) throws IOException {
        weka.core.converters.CSVLoader loader = new weka.core.converters.CSVLoader();
        try {
            // Create CSVLoader
            
            loader.setSource(data);

            // Load dataset
            Instances dataset = loader.getDataSet();
            
            // Set class index to last attribute (Truth column)
            dataset.setClassIndex(dataset.numAttributes() - 1);
            return dataset;
        } catch (Exception e) {
            throw new IOException("Failed to load dataset: " + e.getMessage(), e);
        }finally {
            try {
                loader.reset(); // This releases the file handle
            } catch (Exception ignore) {}
        }
    }

    /**
     * Trains and evaluates the "logistic" classifier on the given dataset.
     * For the evaluation, we apply a 10-fold cross-validation using a start seed with a value of 1.
     *
     * @param dataset The dataset to train and evaluate the logistic classifier on.
     * @return the evaluation object hosting the evaluation results.
     * @throws Exception if the classifier could not be generated successfully.
     */
    // This code was generated with the help of an AI language model (GitHub Copilot / ChatGPT).
    public static Evaluation trainAndEvaluate(Instances dataset) throws Exception {
        // Create and configure the logistic classifier
        Classifier classifier = new Logistic();
        
        // Create evaluator with the dataset
        Evaluation evaluation = new Evaluation(dataset);
        
        // Perform 10-fold cross-validation with seed = 1
        evaluation.crossValidateModel(classifier, dataset, 10, new Random(1));
        
        return evaluation;
    }
}
